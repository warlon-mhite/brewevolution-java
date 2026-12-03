package ch.brewevolution.cheers;

import ch.brewevolution.Brewevolution;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/** Server to clients: the player with this entity id raises the drink in {@code hand}, from now. */
public record CheersGesture(int entityId, InteractionHand hand) implements CustomPacketPayload {
	public static final Type<CheersGesture> TYPE = new Type<>(Brewevolution.id("cheers"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CheersGesture> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, CheersGesture::entityId,
			Cheers.HAND_CODEC, CheersGesture::hand,
			CheersGesture::new);

	@Override
	public Type<CheersGesture> type() {
		return TYPE;
	}
}
