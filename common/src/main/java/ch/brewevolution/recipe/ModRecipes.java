package ch.brewevolution.recipe;

import ch.brewevolution.Brewevolution;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class ModRecipes {
	public static final RecipeSerializer<FermentingRecipe> FERMENTING_SERIALIZER = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER, Brewevolution.id("fermenting"), new FermentingRecipe.Serializer());

	public static final RecipeType<FermentingRecipe> FERMENTING_TYPE = Registry.register(
			BuiltInRegistries.RECIPE_TYPE, Brewevolution.id("fermenting"), new RecipeType<FermentingRecipe>() {
				@Override
				public String toString() {
					return "fermenting";
				}
			});

	public static void registerRecipes() {
	}
}
