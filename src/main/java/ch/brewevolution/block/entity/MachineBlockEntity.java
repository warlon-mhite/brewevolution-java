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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.registry.RegistryWrapper;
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
 *   <li><b>The recipe lookup is cached.</b> Searching the recipe manager on every tick of every
 *       machine is the kind of thing that turns a busy brewery into a tick-lag report; the lookup
 *       only re-runs when the inputs actually change.</li>
 *   <li><b>Progress is one synced integer.</b> It replaces the thirty-one procedures the legacy
 *       mod used to decide which frame of the progress bar to draw.</li>
 * </ul>
 */
public class MachineBlockEntity extends BlockEntity implements ExtendedScreenHandlerFactory<BlockPos>, ImplementedInventory {
	/** Three solid slots: two ingredients plus the vessel the drink is served in. */
	public static final int SOLID_A_SLOT = 0;
	public static final int SOLID_B_SLOT = 1;
	public static final int SOLID_C_SLOT = 2;
	public static final int LIQUID_SLOT = 3;
	public static final int OUTPUT_SLOT = 4;
	public static final int FUEL_SLOT = 5;
	public static final int SIZE = 6;

	private static final int[] SOLID_SLOTS = {SOLID_A_SLOT, SOLID_B_SLOT, SOLID_C_SLOT};

	/** How long one fuel item keeps the alambic running. Four see a full batch through. */
	public static final int TICKS_PER_FUEL = 18000;

	/** The press is loud. Repeat its sound while it works rather than once per batch. */
	private static final int PRESS_SOUND_INTERVAL = 40;

	private static final int[] INPUT_SLOTS = {SOLID_A_SLOT, SOLID_B_SLOT, SOLID_C_SLOT, LIQUID_SLOT, FUEL_SLOT};

	private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
	private final MachineType machine;
	private final boolean burnsFuel;
	private final String translationKey;

	private int progress;
	private int maxProgress;
	private int fuel;

	/** Set whenever the inventory changes; clears once the recipe has been looked up again. */
	private boolean inputsChanged = true;
	private @Nullable RecipeEntry<FermentingRecipe> cachedRecipe;

	private final PropertyDelegate propertyDelegate = new PropertyDelegate() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> progress;
				case 1 -> maxProgress;
				case 2 -> fuel;
				case 3 -> TICKS_PER_FUEL;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> progress = value;
				case 1 -> maxProgress = value;
				case 2 -> fuel = value;
				default -> {
				}
			}
		}

		@Override
		public int size() {
			return 4;
		}
	};

	public MachineBlockEntity(BlockEntityType<?> type, MachineType machine, boolean burnsFuel,
			String translationKey, BlockPos pos, BlockState state) {
		super(type, pos, state);
		this.machine = machine;
		this.burnsFuel = burnsFuel;
		this.translationKey = translationKey;
	}

	public MachineType getMachine() {
		return machine;
	}

	public boolean burnsFuel() {
		return burnsFuel;
	}

	// --- inventory ---------------------------------------------------------------------------

	@Override
	public DefaultedList<ItemStack> getItems() {
		return inventory;
	}

	@Override
	public void markDirty() {
		inputsChanged = true;
		super.markDirty();
	}

	@Override
	public boolean canPlayerUse(PlayerEntity player) {
		return world != null && world.getBlockEntity(pos) == this
				&& player.canInteractWithBlockAt(pos, 4.0);
	}

	/** Hoppers feed the inputs and pull from the output — and never the other way round. */
	@Override
	public int[] getAvailableSlots(Direction side) {
		return side == Direction.DOWN ? new int[]{OUTPUT_SLOT} : INPUT_SLOTS;
	}

	@Override
	public boolean canInsert(int slot, ItemStack stack, @Nullable Direction side) {
		if (slot == OUTPUT_SLOT) {
			return false;
		}
		if (slot == FUEL_SLOT) {
			return burnsFuel && stack.isIn(ModTags.Items.DISTILLERY_FUEL);
		}
		return true;
	}

	@Override
	public boolean canExtract(int slot, ItemStack stack, Direction side) {
		return slot == OUTPUT_SLOT;
	}

	// --- screen ------------------------------------------------------------------------------

	@Override
	public BlockPos getScreenOpeningData(ServerPlayerEntity player) {
		return pos;
	}

	@Override
	public Text getDisplayName() {
		return Text.translatable(translationKey);
	}

	@Override
	public @Nullable ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
		return new MachineScreenHandler(syncId, playerInventory, this, propertyDelegate);
	}

	@Override
	public void onBlockReplaced(BlockPos pos, BlockState oldState) {
		ItemScatterer.spawn(world, pos, this);
		super.onBlockReplaced(pos, oldState);
	}

	// --- persistence -------------------------------------------------------------------------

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
		inputsChanged = true;
		super.readData(view);
	}

	@Override
	public @Nullable Packet<ClientPlayPacketListener> toUpdatePacket() {
		return BlockEntityUpdateS2CPacket.create(this);
	}

	@Override
	public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
		return createNbt(registryLookup);
	}

	// --- the actual work ---------------------------------------------------------------------

	/** Server-side only: {@code MachineBlock.getTicker} returns null on the client. */
	public void tick(World world, BlockPos pos, BlockState state) {
		// Cheapest possible early-out. An idle brewery costs one emptiness check per tick.
		if (isInputEmpty()) {
			if (progress != 0) {
				resetProgress();
				markDirty(world, pos, state);
			}
			return;
		}

		Optional<RecipeEntry<FermentingRecipe>> match = currentRecipe(world);
		if (match.isEmpty()) {
			if (progress != 0) {
				resetProgress();
				markDirty(world, pos, state);
			}
			return;
		}

		FermentingRecipe recipe = match.get().value();
		if (!canAcceptOutput(recipe)) {
			return;
		}
		if (burnsFuel && !consumeFuelIfNeeded()) {
			return;
		}

		maxProgress = recipe.time();
		progress++;
		playWorkingSound(world, pos);
		if (progress >= maxProgress) {
			craft(recipe);
			resetProgress();
		}
		markDirty(world, pos, state);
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

	private Optional<RecipeEntry<FermentingRecipe>> currentRecipe(World world) {
		if (inputsChanged) {
			inputsChanged = false;
			cachedRecipe = ((ServerWorld) world).getRecipeManager()
					.getFirstMatch(ModRecipes.FERMENTING_TYPE, input(), world)
					.orElse(null);
		}
		return Optional.ofNullable(cachedRecipe);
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

	/** Burns one fuel item when the tank runs dry. Returns false if there is nothing to burn. */
	private boolean consumeFuelIfNeeded() {
		if (fuel > 0) {
			fuel--;
			return true;
		}
		ItemStack fuelStack = inventory.get(FUEL_SLOT);
		if (fuelStack.isEmpty() || !fuelStack.isIn(ModTags.Items.DISTILLERY_FUEL)) {
			return false;
		}
		fuelStack.decrement(1);
		fuel = TICKS_PER_FUEL - 1;
		return true;
	}

	private void craft(FermentingRecipe recipe) {
		// Consume exactly what the recipe asked for, whichever slot each ingredient landed in.
		// Claim slots the same way the recipe matched them. Without tracking claims, two
		// ingredients that both accept the contents of one slot — easy to write once recipes are
		// datapack-supplied — would both be taken from it and the other slot left untouched.
		boolean[] claimed = new boolean[SOLID_SLOTS.length];
		for (var required : recipe.inputs()) {
			for (int i = 0; i < SOLID_SLOTS.length; i++) {
				ItemStack stack = inventory.get(SOLID_SLOTS[i]);
				if (!claimed[i] && required.test(stack)) {
					stack.decrement(required.count());
					claimed[i] = true;
					break;
				}
			}
		}

		// The bucket or bottle the liquid came in is handed back, not deleted.
		ItemStack liquid = inventory.get(LIQUID_SLOT);
		if (!liquid.isEmpty()) {
			liquid.decrement(1);
		}
		recipe.container().ifPresent(container -> {
			if (inventory.get(LIQUID_SLOT).isEmpty()) {
				inventory.set(LIQUID_SLOT, container.copy());
			}
		});

		ItemStack output = inventory.get(OUTPUT_SLOT);
		if (output.isEmpty()) {
			inventory.set(OUTPUT_SLOT, recipe.result().copy());
		} else {
			output.increment(recipe.result().getCount());
		}
	}

	private void resetProgress() {
		progress = 0;
		maxProgress = 0;
	}
}
