package ch.brewevolution.recipe;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * What a machine is currently holding. The machine identifies itself so that one recipe type can
 * serve all three without a barrel ever matching an alambic recipe.
 */
public record FermentingRecipeInput(MachineType machine, List<ItemStack> solids, ItemStack liquid)
		implements RecipeInput {

	@Override
	public ItemStack getItem(int slot) {
		return slot < solids.size() ? solids.get(slot) : liquid;
	}

	@Override
	public int size() {
		return solids.size() + 1;
	}
}
