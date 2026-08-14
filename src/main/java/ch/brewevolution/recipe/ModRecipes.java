package ch.brewevolution.recipe;

import ch.brewevolution.Brewevolution;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModRecipes {
	public static final RecipeSerializer<FermentingRecipe> FERMENTING_SERIALIZER = Registry.register(
			Registries.RECIPE_SERIALIZER, Brewevolution.id("fermenting"), new FermentingRecipe.Serializer());

	public static final RecipeType<FermentingRecipe> FERMENTING_TYPE = Registry.register(
			Registries.RECIPE_TYPE, Brewevolution.id("fermenting"), new RecipeType<FermentingRecipe>() {
				@Override
				public String toString() {
					return "fermenting";
				}
			});

	public static void registerRecipes() {
	}
}
