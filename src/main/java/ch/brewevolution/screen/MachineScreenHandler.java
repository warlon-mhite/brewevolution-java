package ch.brewevolution.screen;

import ch.brewevolution.block.entity.MachineBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.BlockPos;

/**
 * One handler for all three machines. Slot coordinates match the generated GUI backgrounds.
 *
 * <p>There is no start button, and so no button packet: the legacy {@code *GUIButtonMessage} ran
 * the entire brewing procedure on receipt with no check that the barrel actually held anything.
 */
public class MachineScreenHandler extends ScreenHandler {
	public static final int ARROW_WIDTH = 24;
	public static final int FLAME_HEIGHT = 14;

	private final Inventory inventory;
	private final PropertyDelegate propertyDelegate;
	private final int machineSlots;
	private final boolean burnsFuel;

	/** Client-side constructor: the block entity is read back from the position we were sent. */
	public MachineScreenHandler(int syncId, PlayerInventory playerInventory, BlockPos pos) {
		this(syncId, playerInventory,
				(MachineBlockEntity) playerInventory.player.getEntityWorld().getBlockEntity(pos),
				new ArrayPropertyDelegate(4));
	}

	public MachineScreenHandler(int syncId, PlayerInventory playerInventory, MachineBlockEntity blockEntity,
			PropertyDelegate propertyDelegate) {
		super(ModScreenHandlers.MACHINE, syncId);
		this.inventory = blockEntity;
		this.propertyDelegate = propertyDelegate;
		this.burnsFuel = blockEntity.burnsFuel();

		addSlot(new Slot(inventory, MachineBlockEntity.SOLID_A_SLOT, 26, 17));
		addSlot(new Slot(inventory, MachineBlockEntity.SOLID_B_SLOT, 44, 17));
		addSlot(new Slot(inventory, MachineBlockEntity.SOLID_C_SLOT, 62, 17));
		addSlot(new Slot(inventory, MachineBlockEntity.LIQUID_SLOT, 26, 38));
		addSlot(new OutputSlot(inventory, MachineBlockEntity.OUTPUT_SLOT, 116, 30));
		if (burnsFuel) {
			addSlot(new Slot(inventory, MachineBlockEntity.FUEL_SLOT, 44, 38));
		}
		this.machineSlots = burnsFuel ? 6 : 5;

		addPlayerInventory(playerInventory);
		addPlayerHotbar(playerInventory);
		addProperties(propertyDelegate);
	}

	public boolean isRunning() {
		return propertyDelegate.get(0) > 0;
	}

	public boolean burnsFuel() {
		return burnsFuel;
	}

	public int getScaledArrowProgress() {
		int progress = propertyDelegate.get(0);
		int maxProgress = propertyDelegate.get(1);
		return maxProgress != 0 ? progress * ARROW_WIDTH / maxProgress : 0;
	}

	public int getScaledFuel() {
		int fuel = propertyDelegate.get(2);
		int maxFuel = propertyDelegate.get(3);
		return maxFuel != 0 ? fuel * FLAME_HEIGHT / maxFuel : 0;
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slotIndex) {
		ItemStack moved = ItemStack.EMPTY;
		Slot slot = slots.get(slotIndex);
		if (slot == null || !slot.hasStack()) {
			return moved;
		}

		ItemStack stack = slot.getStack();
		moved = stack.copy();
		if (slotIndex < machineSlots) {
			if (!insertItem(stack, machineSlots, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!insertItem(stack, 0, machineSlots, false)) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.setStack(ItemStack.EMPTY);
		} else {
			slot.markDirty();
		}
		return moved;
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return inventory.canPlayerUse(player);
	}

	private void addPlayerInventory(PlayerInventory playerInventory) {
		for (int row = 0; row < 3; ++row) {
			for (int col = 0; col < 9; ++col) {
				addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}
	}

	private void addPlayerHotbar(PlayerInventory playerInventory) {
		for (int col = 0; col < 9; ++col) {
			addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
		}
	}

	/** Finished drinks come out; nothing goes in. Stops a hopper from jamming the output slot. */
	private static class OutputSlot extends Slot {
		OutputSlot(Inventory inventory, int index, int x, int y) {
			super(inventory, index, x, y);
		}

		@Override
		public boolean canInsert(ItemStack stack) {
			return false;
		}
	}
}
