package ch.brewevolution.block.entity;

import ch.brewevolution.recipe.FermentingRecipe;
import ch.brewevolution.recipe.FermentingRecipeInput;
import ch.brewevolution.recipe.MachineType;
import ch.brewevolution.recipe.ModRecipes;
import ch.brewevolution.screen.MachineScreenHandler;
import ch.brewevolution.sound.ModSounds;
import ch.brewevolution.util.ModTags;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.ServerRecipeManager;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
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
 *   <li><b>The recipe lookup is cached</b> — by {@link ServerRecipeManager.MatchGetter}, the same
 *       one-entry cache vanilla furnaces use. It re-tests the last match before searching again,
 *       which is what makes the cache safe: an earlier hand-rolled cache here was invalidated from
 *       {@code markDirty()}, a path {@link #craft} does not go through, so a finished batch kept a
 *       stale recipe and brewed itself again from an empty barrel.</li>
 *   <li><b>Progress is one synced integer.</b> It replaces the thirty-one procedures the legacy
 *       mod used to decide which frame of the progress bar to draw.</li>
 * </ul>
 */
public class MachineBlockEntity extends BlockEntity implements ExtendedScreenHandlerFactory<MachineType>, ImplementedInventory {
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

	private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
	private final MachineType machine;
	private final ServerRecipeManager.MatchGetter<FermentingRecipeInput, FermentingRecipe> recipeCache =
			ServerRecipeManager.createCachedMatchGetter(ModRecipes.FERMENTING_TYPE);

	private int progress;
	private int maxProgress;
	private int fuel;

	/**
	 * Both gauges travel as permille rather than as tick counts, because a property delegate is a
	 * <b>signed short</b> on the wire. A 72,000-tick distillation arrives as 6,464 and a 36,000-tick
	 * one as −29,536, which is enough to make the arrow run backwards or never draw at all. Sending
	 * a ratio keeps any recipe time safe, including one a datapack invents later.
	 */
	private final PropertyDelegate propertyDelegate = new PropertyDelegate() {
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
		public int size() {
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
	public DefaultedList<ItemStack> getItems() {
		return inventory;
	}

	@Override
	public boolean canPlayerUse(PlayerEntity player) {
		return world != null && world.getBlockEntity(pos) == this
				&& player.canInteractWithBlockAt(pos, 4.0);
	}

	/** Hoppers feed the inputs from the sides and pull from underneath — never the other way round. */
	@Override
	public int[] getAvailableSlots(Direction side) {
		return side == Direction.DOWN ? EXTRACT_SLOTS : INPUT_SLOTS;
	}

	/**
	 * Route automation to the slot an item actually belongs in. Without this a hopper carrying hops
	 * fills the liquid slot too, and the machine then matches nothing and sits dead with a full
	 * inventory and no way to say why.
	 */
	@Override
	public boolean canInsert(int slot, ItemStack stack, @Nullable Direction side) {
		if (slot == OUTPUT_SLOT) {
			return false;
		}
		if (slot == FUEL_SLOT) {
			return burnsFuel() && stack.isIn(ModTags.Items.DISTILLERY_FUEL);
		}
		if (slot == LIQUID_SLOT) {
			// One container of liquid at a time, so the empty always has somewhere to go back to.
			// A part-poured bottle never matches (see FermentingRecipe.matchesLiquid), so letting a
			// hopper load one would jam the slot with something no recipe will ever consume.
			return stack.isIn(ModTags.Items.MACHINE_LIQUIDS) && !stack.isDamaged()
					&& inventory.get(LIQUID_SLOT).isEmpty();
		}
		return !stack.isIn(ModTags.Items.MACHINE_LIQUIDS)
				&& !(burnsFuel() && stack.isIn(ModTags.Items.DISTILLERY_FUEL));
	}

	/**
	 * Spent containers may leave with the drinks; a full one is still an ingredient. A part-poured
	 * bottle a player left in the slot is neither, so it may leave too rather than block the slot.
	 */
	@Override
	public boolean canExtract(int slot, ItemStack stack, Direction side) {
		return slot == OUTPUT_SLOT
				|| (slot == LIQUID_SLOT && (!stack.isIn(ModTags.Items.MACHINE_LIQUIDS) || stack.isDamaged()));
	}

	// --- screen ------------------------------------------------------------------------------

	/**
	 * The client is told which machine it opened, not where it is: it builds its own inventory and
	 * never looks the block entity up, so a machine broken while the open packet is in flight can
	 * no longer put a {@code ClassCastException} on the network thread and disconnect the player.
	 */
	@Override
	public MachineType getScreenOpeningData(ServerPlayerEntity player) {
		return machine;
	}

	@Override
	public Text getDisplayName() {
		return Text.translatable(machine.translationKey());
	}

	@Override
	public @Nullable ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
		return new MachineScreenHandler(syncId, playerInventory, this, propertyDelegate, machine);
	}

	@Override
	public void onBlockReplaced(BlockPos pos, BlockState oldState) {
		ItemScatterer.spawn(world, pos, this);
		super.onBlockReplaced(pos, oldState);
	}

	// --- persistence -------------------------------------------------------------------------

	// No toUpdatePacket/toInitialChunkDataNbt: nothing renders from this block entity, so pushing
	// its inventory to every client in view distance would be bandwidth spent telling players what
	// is inside a barrel they have not opened.

	@Override
	protected void writeData(WriteView view) {
		super.writeData(view);
		Inventories.writeData(view, inventory);
		view.putInt("progress", progress);
		view.putInt("max_progress", maxProgress);
		view.putInt("fuel", fuel);
	}

	@Override
	protected void readData(ReadView view) {
		Inventories.readData(view, inventory);
		progress = view.getInt("progress", 0);
		maxProgress = view.getInt("max_progress", 0);
		fuel = view.getInt("fuel", 0);
		super.readData(view);
	}

	// --- the actual work ---------------------------------------------------------------------

	/** Server-side only: {@code MachineBlock.getTicker} returns null on the client. */
	public void tick(World world, BlockPos pos, BlockState state) {
		// Cheapest possible early-out. An idle brewery costs one emptiness check per tick.
		if (isInputEmpty()) {
			stall(world, pos);
			return;
		}

		Optional<RecipeEntry<FermentingRecipe>> match = recipeCache.getFirstMatch(input(), (ServerWorld) world);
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
			markDirty(world, pos, state);
		} else {
			world.markDirty(pos);
		}
	}

	/** Nothing to work on: forget any progress, but keep the chunk honest about it. */
	private void stall(World world, BlockPos pos) {
		if (progress != 0) {
			resetProgress();
			world.markDirty(pos);
		}
	}

	/** Audible feedback that a machine is running; the legacy press had a sound and used it. */
	private void playWorkingSound(World world, BlockPos pos) {
		if (machine == MachineType.PRESS && progress % PRESS_SOUND_INTERVAL == 1) {
			world.playSound(null, pos, ModSounds.PRESSING, SoundCategory.BLOCKS, 0.6f, 1f);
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
		ItemStack output = inventory.get(OUTPUT_SLOT);
		ItemStack result = recipe.result();
		if (output.isEmpty()) {
			return true;
		}
		return ItemStack.areItemsAndComponentsEqual(output, result)
				&& output.getCount() + result.getCount() <= output.getMaxCount();
	}

	/** Burns one fuel item. Returns false if there is nothing burnable in the fuel slot. */
	private boolean burnOneFuelItem() {
		ItemStack fuelStack = inventory.get(FUEL_SLOT);
		if (fuelStack.isEmpty() || !fuelStack.isIn(ModTags.Items.DISTILLERY_FUEL)) {
			return false;
		}
		fuelStack.decrement(1);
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

		// Consume exactly what the recipe asked for, from the slots the match itself picked.
		for (int i = 0; i < assignment.length; i++) {
			inventory.get(SOLID_SLOTS[assignment[i]]).decrement(recipe.inputs().get(i).count());
		}
		if (!liquid.isEmpty()) {
			liquid.decrement(1);
		}
		recipe.container().ifPresent(container -> returnContainer(container.copy()));

		ItemStack output = inventory.get(OUTPUT_SLOT);
		if (output.isEmpty()) {
			inventory.set(OUTPUT_SLOT, recipe.result().copy());
		} else {
			output.increment(recipe.result().getCount());
		}
		return true;
	}

	/**
	 * The bucket or bottle the liquid came in is handed back, never deleted. The liquid slot takes
	 * one item at a time, so it is free by now; if something has forced a stack in there anyway,
	 * the container drops at the machine rather than vanishing.
	 */
	private void returnContainer(ItemStack container) {
		if (inventory.get(LIQUID_SLOT).isEmpty()) {
			inventory.set(LIQUID_SLOT, container);
		} else if (world != null) {
			ItemScatterer.spawn(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, container);
		}
	}

	private void resetProgress() {
		progress = 0;
		maxProgress = 0;
	}
}
