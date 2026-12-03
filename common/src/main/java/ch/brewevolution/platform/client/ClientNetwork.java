package ch.brewevolution.platform.client;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.function.Consumer;

/** The client's side of the mod's packets ({@link ch.brewevolution.platform.Network}). */
public interface ClientNetwork {

	/** What the client does with a server's payload of {@code type}; runs on the client's main thread. */
	<T extends CustomPacketPayload> void receive(CustomPacketPayload.Type<T> type, Consumer<T> handler);

	/** Sends {@code payload} to the server the client is playing on. */
	void send(CustomPacketPayload payload);
}
