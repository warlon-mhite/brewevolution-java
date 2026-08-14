package ch.brewevolution.recipe;

import net.minecraft.item.ItemStack;
import net.minecraft.recipe.input.RecipeInput;

import java.util.List;

/**
 * What a machine is currently holding. The machine identifies itself so that one recipe type can
 * serve all three without a barrel ever matching an alambic recipe.
 */
public record FermentingRecipeInput(MachineType machine, List<ItemStack> solids, ItemStack liquid)
		implements RecipeInput {

	@Override
	public ItemStack getStackInSlot(int slot) {
		return slot < solids.size() ? solids.get(slot) : liquid;
	}

	@Override
	public int getSize() {
		return solids.size() + 1;
	}
}
