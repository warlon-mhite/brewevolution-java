package ch.brewevolution.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Every beverage in the mod, expressed as data.
 *
 * <p>The legacy version hard-coded these as nested {@code if} chains, each recipe written twice so
 * the two solid ingredients could be inserted in either order — 2,495 lines across two files. The
 * order-insensitivity is now {@link #assignSolids}, and the recipes themselves are JSON, which
 * means a modpack can add a beverage without touching Java.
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
	public boolean matches(FermentingRecipeInput input, Level world) {
		if (input.machine() != machine) {
			return false;
		}
		return matchesLiquid(input.liquid()) && assignSolids(input.solids()) != null;
	}

	/**
	 * Whether the liquid slot holds what this recipe wants. No {@code liquid} means the slot must be
	 * <b>empty</b>, which is how the press crushes apples — and how a barrel stops dead with the
	 * bucket it just handed back still sitting in there.
	 */
	public boolean matchesLiquid(ItemStack stack) {
		if (liquid.isEmpty()) {
			return stack.isEmpty();
		}
		// A bottle three-quarters poured away is not a charge of cider. Ingredients match on item
		// alone, so without this the alambic would take a nearly empty bottle at full price.
		return !stack.isDamaged() && liquid.get().test(stack);
	}

	/**
	 * Which slot each ingredient takes, or {@code null} if the solids cannot satisfy the recipe.
	 * Slots may be filled in any order, and no occupied slot may be left over — a barrel holding a
	 * stray item is not holding a valid batch.
	 *
	 * <p>This is a bipartite matching, so it backtracks rather than taking the first slot that
	 * fits: given ingredients accepting {@code {x, y}} and {@code {x}} over slots holding
	 * {@code [x, y]}, a greedy pass claims slot 0 twice and reports no match, while the valid
	 * assignment exists. The shipped recipes have disjoint ingredients and would not notice, but
	 * overlapping tag ingredients are exactly what a datapack author writes.
	 *
	 * <p>{@link ch.brewevolution.block.entity.MachineBlockEntity} consumes the returned assignment,
	 * so matching and crafting can never disagree about which slot paid for what.
	 */
	public int @Nullable [] assignSolids(List<ItemStack> solids) {
		int[] assignment = new int[inputs.size()];
		boolean[] claimed = new boolean[solids.size()];
		if (!assign(solids, 0, assignment, claimed)) {
			return null;
		}
		for (int i = 0; i < solids.size(); i++) {
			if (!claimed[i] && !solids.get(i).isEmpty()) {
				return null;
			}
		}
		return assignment;
	}

	private boolean assign(List<ItemStack> solids, int index, int[] assignment, boolean[] claimed) {
		if (index == inputs.size()) {
			return true;
		}
		CountedIngredient required = inputs.get(index);
		for (int slot = 0; slot < solids.size(); slot++) {
			if (claimed[slot] || !required.test(solids.get(slot))) {
				continue;
			}
			claimed[slot] = true;
			assignment[index] = slot;
			if (assign(solids, index + 1, assignment, claimed)) {
				return true;
			}
			claimed[slot] = false;
		}
		return false;
	}

	@Override
	public ItemStack assemble(FermentingRecipeInput input, HolderLookup.Provider lookup) {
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
	public PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return RecipeBookCategories.CRAFTING_MISC;
	}

	@Override
	public boolean isSpecial() {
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

		public static final StreamCodec<RegistryFriendlyByteBuf, FermentingRecipe> STREAM_CODEC = StreamCodec.composite(
				MachineType.PACKET_CODEC, FermentingRecipe::machine,
				CountedIngredient.PACKET_CODEC.apply(ByteBufCodecs.list()), FermentingRecipe::inputs,
				ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC), FermentingRecipe::liquid,
				ItemStack.STREAM_CODEC, FermentingRecipe::result,
				ByteBufCodecs.optional(ItemStack.STREAM_CODEC), FermentingRecipe::container,
				ByteBufCodecs.VAR_INT, FermentingRecipe::time,
				FermentingRecipe::new);

		@Override
		public MapCodec<FermentingRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, FermentingRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
