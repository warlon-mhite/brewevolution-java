package ch.brewevolution.neoforge;

import ch.brewevolution.platform.Network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * NeoForge takes payload types in an event of its own, after the registries; the mod declares them
 * while registering, so they wait for it ({@link Pending}). The client's handlers are given in a client
 * event ({@code NeoForgeClientNetwork}). Handlers run on the game's main thread, NeoForge's default.
 */
public final class NeoForgeNetwork implements Network {
	/** The version both sides must agree on; raise it when a payload's layout changes. */
	private static final String VERSION = "1";

	private final Pending<PayloadRegistrar> payloads = new Pending<>("network payloads");

	/** Listens for the payload event; called by the mod's entry point. */
	void listen(IEventBus modBus) {
		modBus.addListener(RegisterPayloadHandlersEvent.class, event -> payloads.handOver(event.registrar(VERSION)));
	}

	@Override
	public <T extends CustomPacketPayload> void serverbound(CustomPacketPayload.Type<T> type,
			StreamCodec<? super RegistryFriendlyByteBuf, T> codec, ServerHandler<T> handler) {
		payloads.add(registrar -> registrar.playToServer(type, codec,
				(payload, context) -> handler.handle(payload, (ServerPlayer) context.player())));
	}

	@Override
	public <T extends CustomPacketPayload> void clientbound(CustomPacketPayload.Type<T> type,
			StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
		payloads.add(registrar -> registrar.playToClient(type, codec));
	}

	@Override
	public void sendToTrackingAndSelf(ServerPlayer player, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, payload);
	}
}
