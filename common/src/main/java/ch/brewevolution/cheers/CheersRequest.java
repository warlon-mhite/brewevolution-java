package ch.brewevolution.cheers;

import ch.brewevolution.Brewevolution;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/** Client to server: the player pressed the cheers key, holding a drink in {@code hand}. */
public record CheersRequest(InteractionHand hand) implements CustomPacketPayload {
	public static final Type<CheersRequest> TYPE = new Type<>(Brewevolution.id("cheers_request"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CheersRequest> STREAM_CODEC =
			Cheers.HAND_CODEC.map(CheersRequest::new, CheersRequest::hand).cast();

	@Override
	public Type<CheersRequest> type() {
		return TYPE;
	}
}
