package ch.brewevolution.component;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * The item a drink is served in, kept on the drink so the same item comes back when it is finished:
 * a goat horn returns with its own sound, its name and anything else it carried.
 *
 * <p>Saved as a plain item stack. The record exists for equality: an {@link ItemStack} compares by
 * identity, so a component holding one bare would make two identical drinks unequal, and every menu
 * would resend the slot each tick thinking it had changed. Vanilla wraps its own stack-holding
 * components (a bundle's contents, a crossbow's charge) for the same reason.
 */
public record Vessel(ItemStack stack) {
	public static final Codec<Vessel> CODEC = ItemStack.CODEC.xmap(Vessel::new, Vessel::stack);
	public static final StreamCodec<RegistryFriendlyByteBuf, Vessel> STREAM_CODEC =
			ItemStack.STREAM_CODEC.map(Vessel::new, Vessel::stack);

	public Vessel {
		stack = stack.copy();
	}

	/** A copy of the stored item, safe to hand to a player. */
	@Override
	public ItemStack stack() {
		return stack.copy();
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof Vessel vessel && ItemStack.matches(stack, vessel.stack);
	}

	@Override
	public int hashCode() {
		return ItemStack.hashItemAndComponents(stack) * 31 + stack.getCount();
	}
}
