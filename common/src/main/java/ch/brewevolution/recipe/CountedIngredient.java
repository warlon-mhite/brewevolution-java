package ch.brewevolution.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * An ingredient plus how many of it. Vanilla's {@link Ingredient} carries no count, and every one
 * of these recipes needs one ("four hops", "sixteen baked potatoes").
 *
 * <p>{@code vessel} marks the item the drink is served in rather than brewed from: the machine
 * stores the stack it consumed on the result ({@link ch.brewevolution.component.ModComponents#VESSEL}),
 * and the drink hands that same stack back once it is finished.
 */
public record CountedIngredient(Ingredient ingredient, int count, boolean vessel) {
	public static final Codec<CountedIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Ingredient.CODEC.fieldOf("ingredient").forGetter(CountedIngredient::ingredient),
			Codec.INT.optionalFieldOf("count", 1).forGetter(CountedIngredient::count),
			Codec.BOOL.optionalFieldOf("vessel", false).forGetter(CountedIngredient::vessel)
	).apply(instance, CountedIngredient::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, CountedIngredient> PACKET_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, CountedIngredient::ingredient,
			ByteBufCodecs.VAR_INT, CountedIngredient::count,
			ByteBufCodecs.BOOL, CountedIngredient::vessel,
			CountedIngredient::new);

	public boolean test(ItemStack stack) {
		return ingredient.test(stack) && stack.getCount() >= count;
	}
}
