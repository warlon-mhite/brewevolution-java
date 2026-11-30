package ch.brewevolution.screen;

import ch.brewevolution.block.entity.MachineBlockEntity;
import ch.brewevolution.recipe.MachineType;
import ch.brewevolution.util.ModTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * One handler for all three machines. Slot coordinates match the generated GUI backgrounds.
 *
 * <p>There is no start button, and so no button packet: the legacy {@code *GUIButtonMessage} ran
 * the entire brewing procedure on receipt with no check that the barrel actually held anything.
 */
public class MachineScreenHandler extends AbstractContainerMenu {
	public static final int ARROW_WIDTH = 24;
	public static final int FLAME_HEIGHT = 14;

	private final Container inventory;
	private final ContainerData propertyDelegate;
	private final MachineType machine;
	private final int machineSlots;

	/**
	 * Client-side constructor. It builds its own inventory rather than casting whatever block
	 * entity happens to be at a position — the contents arrive through the handler's own slot
	 * sync anyway, and the lookup was one missing block entity away from an NPE on the network
	 * thread, which disconnects the player.
	 */
	public MachineScreenHandler(int syncId, Inventory playerInventory, MachineType machine) {
		this(syncId, playerInventory, new SimpleContainer(MachineBlockEntity.SIZE),
				new SimpleContainerData(MachineBlockEntity.PROPERTY_COUNT), machine);
	}

	public MachineScreenHandler(int syncId, Inventory playerInventory, Container inventory,
			ContainerData propertyDelegate, MachineType machine) {
		super(ModScreenHandlers.MACHINE, syncId);
		this.inventory = inventory;
		this.propertyDelegate = propertyDelegate;
		this.machine = machine;

		addSlot(new Slot(inventory, MachineBlockEntity.SOLID_A_SLOT, 26, 17));
		addSlot(new Slot(inventory, MachineBlockEntity.SOLID_B_SLOT, 44, 17));
		addSlot(new Slot(inventory, MachineBlockEntity.SOLID_C_SLOT, 62, 17));
		addSlot(new LiquidSlot(inventory, MachineBlockEntity.LIQUID_SLOT, 26, 38));
		addSlot(new OutputSlot(inventory, MachineBlockEntity.OUTPUT_SLOT, 116, 30));
		if (machine.burnsFuel()) {
			addSlot(new FilteredSlot(inventory, MachineBlockEntity.FUEL_SLOT, 44, 38,
					ModTags.Items.DISTILLERY_FUEL));
		}
		this.machineSlots = machine.burnsFuel() ? 6 : 5;

		addPlayerInventory(playerInventory);
		addPlayerHotbar(playerInventory);
		addDataSlots(propertyDelegate);
	}

	public MachineType getMachine() {
		return machine;
	}

	public boolean burnsFuel() {
		return machine.burnsFuel();
	}

	/** Both gauges arrive as permille; see {@code MachineBlockEntity.propertyDelegate}. */
	public int getScaledArrowProgress() {
		return propertyDelegate.get(MachineBlockEntity.PROGRESS_PROPERTY) * ARROW_WIDTH
				/ MachineBlockEntity.PERMILLE;
	}

	public int getScaledFuel() {
		return propertyDelegate.get(MachineBlockEntity.FUEL_PROPERTY) * FLAME_HEIGHT
				/ MachineBlockEntity.PERMILLE;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		ItemStack moved = ItemStack.EMPTY;
		Slot slot = slots.get(slotIndex);
		if (slot == null || !slot.hasItem()) {
			return moved;
		}

		ItemStack stack = slot.getItem();
		moved = stack.copy();
		if (slotIndex < machineSlots) {
			if (!moveItemStackTo(stack, machineSlots, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!insertIntoMachine(stack)) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return moved;
	}

	/**
	 * Shift-clicking sends each item where it is useful: fuel under the alambic, liquids to the
	 * liquid slot, everything else to the ingredient slots. Scanning the slots in index order would
	 * drop blaze powder into the first free ingredient slot instead.
	 */
	private boolean insertIntoMachine(ItemStack stack) {
		if (burnsFuel() && stack.is(ModTags.Items.DISTILLERY_FUEL)) {
			return moveItemStackTo(stack, MachineBlockEntity.FUEL_SLOT, MachineBlockEntity.FUEL_SLOT + 1, false);
		}
		if (stack.is(ModTags.Items.MACHINE_LIQUIDS)) {
			return moveItemStackTo(stack, MachineBlockEntity.LIQUID_SLOT, MachineBlockEntity.LIQUID_SLOT + 1, false);
		}
		return moveItemStackTo(stack, MachineBlockEntity.SOLID_A_SLOT, MachineBlockEntity.LIQUID_SLOT, false);
	}

	@Override
	public boolean stillValid(Player player) {
		return inventory.stillValid(player);
	}

	private void addPlayerInventory(Inventory playerInventory) {
		for (int row = 0; row < 3; ++row) {
			for (int col = 0; col < 9; ++col) {
				addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}
	}

	private void addPlayerHotbar(Inventory playerInventory) {
		for (int col = 0; col < 9; ++col) {
			addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
		}
	}

	/** Finished drinks come out; nothing goes in. Stops a hopper from jamming the output slot. */
	private static class OutputSlot extends Slot {
		OutputSlot(Container inventory, int index, int x, int y) {
			super(inventory, index, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return false;
		}
	}

	private static class FilteredSlot extends Slot {
		private final TagKey<Item> accepted;

		FilteredSlot(Container inventory, int index, int x, int y, TagKey<Item> accepted) {
			super(inventory, index, x, y);
			this.accepted = accepted;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return stack.is(accepted);
		}
	}

	/**
	 * One bucket or bottle at a time. The machine hands the empty container back into this slot
	 * when a batch finishes, so it has to be free by then — a stack of sixty-four cider bottles
	 * would otherwise return sixty-three empties into an occupied slot and lose every one.
	 */
	private static class LiquidSlot extends FilteredSlot {
		LiquidSlot(Container inventory, int index, int x, int y) {
			super(inventory, index, x, y, ModTags.Items.MACHINE_LIQUIDS);
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}
	}
}
