package ch.brewevolution.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;

/**
 * An ingredient plus how many of it. Vanilla's {@link Ingredient} carries no count, and every one
 * of these recipes needs one ("four hops", "sixteen baked potatoes").
 */
public record CountedIngredient(Ingredient ingredient, int count) {
	public static final Codec<CountedIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Ingredient.DISALLOW_EMPTY_CODEC.fieldOf("ingredient").forGetter(CountedIngredient::ingredient),
			Codec.INT.optionalFieldOf("count", 1).forGetter(CountedIngredient::count)
	).apply(instance, CountedIngredient::new));

	public static final PacketCodec<RegistryByteBuf, CountedIngredient> PACKET_CODEC = PacketCodec.tuple(
			Ingredient.PACKET_CODEC, CountedIngredient::ingredient,
			PacketCodecs.VAR_INT, CountedIngredient::count,
			CountedIngredient::new);

	public boolean test(ItemStack stack) {
		return ingredient.test(stack) && stack.getCount() >= count;
	}
}
