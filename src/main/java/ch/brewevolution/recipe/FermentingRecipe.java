package ch.brewevolution.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.IngredientPlacement;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.book.RecipeBookCategories;
import net.minecraft.recipe.book.RecipeBookCategory;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

import java.util.List;
import java.util.Optional;

/**
 * Every beverage in the mod, expressed as data.
 *
 * <p>The legacy version hard-coded these as nested {@code if} chains, each recipe written twice so
 * the two solid ingredients could be inserted in either order — 2,495 lines across two files. The
 * order-insensitivity is now four lines of matching in {@link #matchesSolids}, and the recipes
 * themselves are JSON, which means a modpack can add a beverage without touching Java.
 */
public record FermentingRecipe(
		MachineType machine,
		List<CountedIngredient> inputs,
		Optional<Ingredient> liquid,
		ItemStack result,
		Optional<ItemStack> container,
		int time
) implements Recipe<FermentingRecipeInput> {

	@Override
	public boolean matches(FermentingRecipeInput input, World world) {
		if (input.machine() != machine) {
			return false;
		}
		if (liquid.isPresent()) {
			if (!liquid.get().test(input.liquid())) {
				return false;
			}
		} else if (!input.liquid().isEmpty()) {
			return false;
		}
		return matchesSolids(input.solids());
	}

	/**
	 * Order-insensitive match: each required ingredient claims one distinct slot, and no occupied
	 * slot may be left over. With at most three inputs a greedy pass is exact — and it replaces the
	 * mirrored branches the generated code needed for every single recipe.
	 */
	private boolean matchesSolids(List<ItemStack> solids) {
		boolean[] claimed = new boolean[solids.size()];
		for (CountedIngredient required : inputs) {
			int slot = -1;
			for (int i = 0; i < solids.size(); i++) {
				if (!claimed[i] && required.test(solids.get(i))) {
					slot = i;
					break;
				}
			}
			if (slot < 0) {
				return false;
			}
			claimed[slot] = true;
		}
		for (int i = 0; i < solids.size(); i++) {
			if (!claimed[i] && !solids.get(i).isEmpty()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack craft(FermentingRecipeInput input, RegistryWrapper.WrapperLookup lookup) {
		return result.copy();
	}

	@Override
	public RecipeSerializer<? extends Recipe<FermentingRecipeInput>> getSerializer() {
		return ModRecipes.FERMENTING_SERIALIZER;
	}

	@Override
	public RecipeType<? extends Recipe<FermentingRecipeInput>> getType() {
		return ModRecipes.FERMENTING_TYPE;
	}

	/** These never appear in the recipe book — they are machine recipes, not crafting recipes. */
	@Override
	public IngredientPlacement getIngredientPlacement() {
		return IngredientPlacement.NONE;
	}

	@Override
	public RecipeBookCategory getRecipeBookCategory() {
		return RecipeBookCategories.CRAFTING_MISC;
	}

	@Override
	public boolean isIgnoredInRecipeBook() {
		return true;
	}

	public static class Serializer implements RecipeSerializer<FermentingRecipe> {
		public static final MapCodec<FermentingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				MachineType.CODEC.fieldOf("machine").forGetter(FermentingRecipe::machine),
				CountedIngredient.CODEC.listOf().fieldOf("inputs").forGetter(FermentingRecipe::inputs),
				Ingredient.CODEC.optionalFieldOf("liquid").forGetter(FermentingRecipe::liquid),
				ItemStack.CODEC.fieldOf("result").forGetter(FermentingRecipe::result),
				ItemStack.CODEC.optionalFieldOf("container").forGetter(FermentingRecipe::container),
				com.mojang.serialization.Codec.INT.fieldOf("time").forGetter(FermentingRecipe::time)
		).apply(instance, FermentingRecipe::new));

		public static final PacketCodec<RegistryByteBuf, FermentingRecipe> STREAM_CODEC = PacketCodec.tuple(
				MachineType.PACKET_CODEC, FermentingRecipe::machine,
				CountedIngredient.PACKET_CODEC.collect(PacketCodecs.toList()), FermentingRecipe::inputs,
				PacketCodecs.optional(Ingredient.PACKET_CODEC), FermentingRecipe::liquid,
				ItemStack.PACKET_CODEC, FermentingRecipe::result,
				PacketCodecs.optional(ItemStack.PACKET_CODEC), FermentingRecipe::container,
				PacketCodecs.VAR_INT, FermentingRecipe::time,
				FermentingRecipe::new);

		@Override
		public MapCodec<FermentingRecipe> codec() {
			return CODEC;
		}

		@Override
		public PacketCodec<RegistryByteBuf, FermentingRecipe> packetCodec() {
			return STREAM_CODEC;
		}
	}
}
