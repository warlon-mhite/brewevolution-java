package ch.brewevolution.neoforge.client;

import ch.brewevolution.neoforge.NeoForgeNetwork;
import ch.brewevolution.platform.Services;
import ch.brewevolution.platform.client.ClientNetwork;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.Consumer;

/**
 * NeoForge 21.1 takes a payload's client handler with its type, on both sides: the common side
 * registers one that passes the payload on, and the client says here where to.
 */
public final class NeoForgeClientNetwork implements ClientNetwork {
	@Override
	public <T extends CustomPacketPayload> void receive(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		((NeoForgeNetwork) Services.NETWORK).onClient(type, handler);
	}

	@Override
	public void send(CustomPacketPayload payload) {
		PacketDistributor.sendToServer(payload);
	}
}
