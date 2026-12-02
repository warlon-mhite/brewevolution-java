package ch.brewevolution.block.entity;

import ch.brewevolution.component.ModComponents;
import ch.brewevolution.component.Vessel;
import ch.brewevolution.recipe.CountedIngredient;
import ch.brewevolution.recipe.FermentingRecipe;
import ch.brewevolution.recipe.FermentingRecipeInput;
import ch.brewevolution.recipe.MachineType;
import ch.brewevolution.recipe.ModRecipes;
import ch.brewevolution.screen.MachineScreenHandler;
import ch.brewevolution.sound.ModSounds;
import ch.brewevolution.util.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * All three machines. The barrel, the alambic and the press differ only in which recipes they
 * accept and whether they burn fuel, so they share one block entity, one screen handler and one
 * slot layout.
 *
 * <p>Three things here are deliberate departures from the legacy version:
 * <ul>
 *   <li><b>No start button.</b> The machine runs whenever its contents match a recipe, like a
 *       furnace. The legacy GUI button sent a packet that ran the whole brewing procedure with no
 *       server-side validation, so a modified client could brew from an empty barrel. Removing the
 *       packet removes the exploit rather than patching it.</li>
 *   <li><b>The recipe lookup is cached</b> — by {@link RecipeManager.CachedCheck}, the same
 *       one-entry cache vanilla furnaces use. It re-tests the last match before searching again,
 *       which is what makes the cache safe: an earlier hand-rolled cache here was invalidated from
 *       {@code setChanged()}, a path {@link #craft} does not go through, so a finished batch kept a
 *       stale recipe and brewed itself again from an empty barrel.</li>
 *   <li><b>Progress is one synced integer.</b> It replaces the thirty-one procedures the legacy
 *       mod used to decide which frame of the progress bar to draw.</li>
 * </ul>
 */
public class MachineBlockEntity extends BlockEntity implements MenuProvider, ImplementedInventory {
	/** Three solid slots: two ingredients plus the vessel the drink is served in. */
	public static final int SOLID_A_SLOT = 0;
	public static final int SOLID_B_SLOT = 1;
	public static final int SOLID_C_SLOT = 2;
	public static final int LIQUID_SLOT = 3;
	public static final int OUTPUT_SLOT = 4;
	public static final int FUEL_SLOT = 5;
	public static final int SIZE = 6;

	/** Arrow fill and flame height, as permille. See {@link #propertyDelegate}. */
	public static final int PROGRESS_PROPERTY = 0;
	public static final int FUEL_PROPERTY = 1;
	public static final int PROPERTY_COUNT = 2;
	public static final int PERMILLE = 1000;

	private static final int[] SOLID_SLOTS = {SOLID_A_SLOT, SOLID_B_SLOT, SOLID_C_SLOT};

	/**
	 * How long one fuel item keeps the alambic running — one blaze powder per 60-minute batch.
	 * The original ran a 0–5 gauge docked one notch per batch and topped up from a single powder,
	 * so a powder covered four or five distillations of one bottle each. This is the same price per
	 * bottle, charged per batch instead of per gauge notch.
	 */
	public static final int TICKS_PER_FUEL = 72000;

	/** The press is loud. Repeat its sound while it works rather than once per batch. */
	private static final int PRESS_SOUND_INTERVAL = 40;

	private static final int[] INPUT_SLOTS = {SOLID_A_SLOT, SOLID_B_SLOT, SOLID_C_SLOT, LIQUID_SLOT, FUEL_SLOT};
	/** Hoppers underneath take the finished drinks and the containers the machine handed back. */
	private static final int[] EXTRACT_SLOTS = {OUTPUT_SLOT, LIQUID_SLOT};

	private final NonNullList<ItemStack> inventory = NonNullList.withSize(SIZE, ItemStack.EMPTY);
	private final MachineType machine;
	private final RecipeManager.CachedCheck<FermentingRecipeInput, FermentingRecipe> recipeCache =
			RecipeManager.createCheck(ModRecipes.FERMENTING_TYPE);

	private int progress;
	private int maxProgress;
	private int fuel;

	/**
	 * Both gauges travel as permille rather than as tick counts, because a property delegate is a
	 * <b>signed short</b> on the wire. A 72,000-tick distillation arrives as 6,464 and a 36,000-tick
	 * one as −29,536, which is enough to make the arrow run backwards or never draw at all. Sending
	 * a ratio keeps any recipe time safe, including one a datapack invents later.
	 */
	private final ContainerData propertyDelegate = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case PROGRESS_PROPERTY -> maxProgress > 0 ? progress * PERMILLE / maxProgress : 0;
				case FUEL_PROPERTY -> fuel * PERMILLE / TICKS_PER_FUEL;
				default -> 0;
			};
		}

		/** Never called: the server only reads, and the client receives into its own array. */
		@Override
		public void set(int index, int value) {
		}

		@Override
		public int getCount() {
			return PROPERTY_COUNT;
		}
	};

	public MachineBlockEntity(BlockEntityType<?> type, MachineType machine, BlockPos pos, BlockState state) {
		super(type, pos, state);
		this.machine = machine;
	}

	private boolean burnsFuel() {
		return machine.burnsFuel();
	}

	// --- inventory ---------------------------------------------------------------------------

	@Override
	public NonNullList<ItemStack> getItems() {
		return inventory;
	}

	@Override
	public boolean stillValid(Player player) {
		return level != null && level.getBlockEntity(worldPosition) == this
				&& player.isWithinBlockInteractionRange(worldPosition, 4.0);
	}

	/** Hoppers feed the inputs from the sides and pull from underneath — never the other way round. */
	@Override
	public int[] getSlotsForFace(Direction side) {
		return side == Direction.DOWN ? EXTRACT_SLOTS : INPUT_SLOTS;
	}

	/**
	 * Route automation to the slot an item actually belongs in. Without this a hopper carrying hops
	 * fills the liquid slot too, and the machine then matches nothing and sits dead with a full
	 * inventory and no way to say why.
	 */
	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
		if (slot == OUTPUT_SLOT) {
			return false;
		}
		if (slot == FUEL_SLOT) {
			return burnsFuel() && stack.is(ModTags.Items.DISTILLERY_FUEL);
		}
		if (slot == LIQUID_SLOT) {
			// One container of liquid at a time, so the empty always has somewhere to go back to.
			// A part-poured bottle never matches (see FermentingRecipe.matchesLiquid), so letting a
			// hopper load one would jam the slot with something no recipe will ever consume.
			return stack.is(ModTags.Items.MACHINE_LIQUIDS) && !stack.isDamaged()
					&& inventory.get(LIQUID_SLOT).isEmpty();
		}
		return !stack.is(ModTags.Items.MACHINE_LIQUIDS)
				&& !(burnsFuel() && stack.is(ModTags.Items.DISTILLERY_FUEL));
	}

	/**
	 * Spent containers may leave with the drinks; a full one is still an ingredient. A part-poured
	 * bottle a player left in the slot is neither, so it may leave too rather than block the slot.
	 */
	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return slot == OUTPUT_SLOT
				|| (slot == LIQUID_SLOT && (!stack.is(ModTags.Items.MACHINE_LIQUIDS) || stack.isDamaged()));
	}

	// --- screen ------------------------------------------------------------------------------

	/**
	 * What the menu sends the client as it opens: which machine, not where it is. The client builds
	 * its own inventory and never looks the block entity up, so a machine broken while the open
	 * packet is in flight can no longer put a {@code ClassCastException} on the network thread and
	 * disconnect the player.
	 */
	public MachineType machine() {
		return machine;
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable(machine.translationKey());
	}

	@Override
	public @Nullable AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
		return new MachineScreenHandler(syncId, playerInventory, this, propertyDelegate, machine);
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState oldState) {
		Containers.dropContents(level, pos, this);
		super.preRemoveSideEffects(pos, oldState);
	}

	// --- persistence -------------------------------------------------------------------------

	// No toUpdatePacket/toInitialChunkDataNbt: nothing renders from this block entity, so pushing
	// its inventory to every client in view distance would be bandwidth spent telling players what
	// is inside a barrel they have not opened.

	@Override
	protected void saveAdditional(ValueOutput view) {
		super.saveAdditional(view);
		ContainerHelper.saveAllItems(view, inventory);
		view.putInt("progress", progress);
		view.putInt("max_progress", maxProgress);
		view.putInt("fuel", fuel);
	}

	@Override
	protected void loadAdditional(ValueInput view) {
		ContainerHelper.loadAllItems(view, inventory);
		progress = view.getIntOr("progress", 0);
		maxProgress = view.getIntOr("max_progress", 0);
		fuel = view.getIntOr("fuel", 0);
		super.loadAdditional(view);
	}

	// --- the actual work ---------------------------------------------------------------------

	/** Server-side only: {@code MachineBlock.getTicker} returns null on the client. */
	public void tick(Level world, BlockPos pos, BlockState state) {
		// Cheapest possible early-out. An idle brewery costs one emptiness check per tick.
		if (isInputEmpty()) {
			stall(world, pos);
			return;
		}

		Optional<RecipeHolder<FermentingRecipe>> match = recipeCache.getRecipeFor(input(), (ServerLevel) world);
		if (match.isEmpty()) {
			stall(world, pos);
			return;
		}

		FermentingRecipe recipe = match.get().value();
		if (!canAcceptOutput(recipe)) {
			return;
		}
		boolean itemsChanged = false;
		if (burnsFuel()) {
			if (fuel > 0) {
				fuel--;
			} else if (burnOneFuelItem()) {
				itemsChanged = true;
			} else {
				return;
			}
		}

		maxProgress = recipe.time();
		progress++;
		playWorkingSound(world, pos);
		if (progress >= maxProgress) {
			itemsChanged |= craft(recipe);
			resetProgress();
		}

		if (itemsChanged) {
			// The three-argument overload walks the neighbours looking for comparators. Worth it
			// when the contents changed; pure waste on the eighteen thousand ticks in between,
			// which is why vanilla's furnace gates it the same way.
			setChanged(world, pos, state);
		} else {
			world.blockEntityChanged(pos);
		}
	}

	/** Nothing to work on: forget any progress, but keep the chunk honest about it. */
	private void stall(Level world, BlockPos pos) {
		if (progress != 0) {
			resetProgress();
			world.blockEntityChanged(pos);
		}
	}

	/** Audible feedback that a machine is running; the legacy press had a sound and used it. */
	private void playWorkingSound(Level world, BlockPos pos) {
		if (machine == MachineType.PRESS && progress % PRESS_SOUND_INTERVAL == 1) {
			world.playSound(null, pos, ModSounds.PRESSING, SoundSource.BLOCKS, 0.6f, 1f);
		}
	}

	private boolean isInputEmpty() {
		for (int slot : SOLID_SLOTS) {
			if (!inventory.get(slot).isEmpty()) {
				return false;
			}
		}
		return inventory.get(LIQUID_SLOT).isEmpty();
	}

	private FermentingRecipeInput input() {
		return new FermentingRecipeInput(machine,
				List.of(inventory.get(SOLID_A_SLOT), inventory.get(SOLID_B_SLOT), inventory.get(SOLID_C_SLOT)),
				inventory.get(LIQUID_SLOT));
	}

	private boolean canAcceptOutput(FermentingRecipe recipe) {
		int[] assignment = recipe.assignSolids(input().solids());
		if (assignment == null) {
			// craft() refuses this batch anyway: nothing to make room for.
			return true;
		}
		ItemStack output = inventory.get(OUTPUT_SLOT);
		ItemStack result = result(recipe, assignment);
		if (output.isEmpty()) {
			return true;
		}
		return ItemStack.isSameItemSameComponents(output, result)
				&& output.getCount() + result.getCount() <= output.getMaxStackSize();
	}

	/** Burns one fuel item. Returns false if there is nothing burnable in the fuel slot. */
	private boolean burnOneFuelItem() {
		ItemStack fuelStack = inventory.get(FUEL_SLOT);
		if (fuelStack.isEmpty() || !fuelStack.is(ModTags.Items.DISTILLERY_FUEL)) {
			return false;
		}
		fuelStack.shrink(1);
		fuel = TICKS_PER_FUEL - 1;
		return true;
	}

	/**
	 * Consumes the inputs and produces the result. Returns false, <b>having touched nothing</b>, if
	 * the contents no longer satisfy the recipe.
	 *
	 * <p>That check is not paranoia. A datapack reload between the match and this call, or another
	 * mod pulling a stack out in the same tick, would otherwise mint the output for free — and it
	 * is the second half of the duplication bug this class used to have, where a stale cached
	 * recipe consumed nothing and produced a full batch anyway.
	 */
	private boolean craft(FermentingRecipe recipe) {
		List<ItemStack> solids = input().solids();
		int[] assignment = recipe.assignSolids(solids);
		if (assignment == null) {
			return false;
		}
		ItemStack liquid = inventory.get(LIQUID_SLOT);
		if (!recipe.matchesLiquid(liquid)) {
			return false;
		}
		// Before anything is consumed: the vessel is copied from the stack about to be spent.
		ItemStack result = result(recipe, assignment);

		// Consume exactly what the recipe asked for, from the slots the match itself picked.
		for (int i = 0; i < assignment.length; i++) {
			inventory.get(SOLID_SLOTS[assignment[i]]).shrink(recipe.inputs().get(i).count());
		}
		if (!liquid.isEmpty()) {
			liquid.shrink(1);
		}
		recipe.container().ifPresent(container -> returnContainer(container.copy()));

		ItemStack output = inventory.get(OUTPUT_SLOT);
		if (output.isEmpty()) {
			inventory.set(OUTPUT_SLOT, result);
		} else {
			output.grow(result.getCount());
		}
		return true;
	}

	/**
	 * What this batch makes: the recipe's result, carrying the item it is served in when the recipe
	 * marks an input as the vessel. The goat horn that went into the barrel rides on the mead horn
	 * and comes back, variant and all, when the last serving is drunk.
	 */
	private ItemStack result(FermentingRecipe recipe, int[] assignment) {
		ItemStack result = recipe.result().copy();
		List<CountedIngredient> inputs = recipe.inputs();
		for (int i = 0; i < inputs.size(); i++) {
			if (inputs.get(i).vessel()) {
				ItemStack vessel = inventory.get(SOLID_SLOTS[assignment[i]]);
				result.set(ModComponents.VESSEL, new Vessel(vessel.copyWithCount(1)));
			}
		}
		return result;
	}

	/**
	 * The bucket or bottle the liquid came in is handed back, never deleted. The liquid slot takes
	 * one item at a time, so it is free by now; if something has forced a stack in there anyway,
	 * the container drops at the machine rather than vanishing.
	 */
	private void returnContainer(ItemStack container) {
		if (inventory.get(LIQUID_SLOT).isEmpty()) {
			inventory.set(LIQUID_SLOT, container);
		} else if (level != null) {
			Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, container);
		}
	}

	private void resetProgress() {
		progress = 0;
		maxProgress = 0;
	}
}
