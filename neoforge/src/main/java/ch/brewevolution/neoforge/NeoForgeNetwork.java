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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * NeoForge takes payload types in an event of its own, after the registries; the mod declares them
 * while registering, so they wait for it ({@link Pending}). On 21.1 a server-to-client payload is
 * registered with its client handler, on both sides: the one given here hands the payload to whatever
 * the client said to do with it ({@link #onClient}); a dedicated server never calls it. Handlers run on
 * the game's main thread, NeoForge's default.
 */
public final class NeoForgeNetwork implements Network {
	/** The version both sides must agree on; raise it when a payload's layout changes. */
	private static final String VERSION = "1";

	private final Pending<PayloadRegistrar> payloads = new Pending<>("network payloads");
	private final Map<CustomPacketPayload.Type<?>, Consumer<CustomPacketPayload>> clientHandlers = new ConcurrentHashMap<>();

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
		payloads.add(registrar -> registrar.playToClient(type, codec, (payload, context) -> {
			Consumer<CustomPacketPayload> handler = clientHandlers.get(type);
			if (handler != null) {
				handler.accept(payload);
			}
		}));
	}

	/** What the client does with a payload of {@code type}; set by the client's side ({@code NeoForgeClientNetwork}). */
	@SuppressWarnings("unchecked")
	public <T extends CustomPacketPayload> void onClient(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		clientHandlers.put(type, payload -> handler.accept((T) payload));
	}

	@Override
	public void sendToTrackingAndSelf(ServerPlayer player, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, payload);
	}
}
