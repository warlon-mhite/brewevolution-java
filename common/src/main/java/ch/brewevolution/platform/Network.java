package ch.brewevolution.platform;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * The mod's own packets, as each loader carries them. The payload types are declared while the mod
 * starts, on both sides; the client's side of a server-to-client payload is
 * {@link ch.brewevolution.platform.client.ClientNetwork}.
 */
public interface Network {

	/** A payload a client sends; {@code handler} runs on the server thread for each one received. */
	<T extends CustomPacketPayload> void serverbound(CustomPacketPayload.Type<T> type,
			StreamCodec<? super RegistryFriendlyByteBuf, T> codec, ServerHandler<T> handler);

	/** A payload the server sends; the client says what it does with it. */
	<T extends CustomPacketPayload> void clientbound(CustomPacketPayload.Type<T> type,
			StreamCodec<? super RegistryFriendlyByteBuf, T> codec);

	/** Sends {@code payload} to {@code player} and to every player whose client has them in sight. */
	void sendToTrackingAndSelf(ServerPlayer player, CustomPacketPayload payload);

	@FunctionalInterface
	interface ServerHandler<T> {
		void handle(T payload, ServerPlayer sender);
	}
}
