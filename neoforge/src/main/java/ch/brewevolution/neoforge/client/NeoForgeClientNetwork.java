package ch.brewevolution.neoforge.client;

import ch.brewevolution.neoforge.Pending;
import ch.brewevolution.platform.client.ClientNetwork;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

import java.util.function.Consumer;

/** The client's payload handlers wait for NeoForge's client event for them ({@link Pending}). */
public final class NeoForgeClientNetwork implements ClientNetwork {
	private final Pending<RegisterClientPayloadHandlersEvent> handlers = new Pending<>("client payload handlers");

	/** Hands every handler to the event; {@code NeoForgeClientRegistration} listens for it. */
	void handOver(RegisterClientPayloadHandlersEvent event) {
		handlers.handOver(event);
	}

	@Override
	public <T extends CustomPacketPayload> void receive(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		handlers.add(event -> event.register(type, (payload, context) -> handler.accept(payload)));
	}

	@Override
	public void send(CustomPacketPayload payload) {
		ClientPacketDistributor.sendToServer(payload);
	}
}
