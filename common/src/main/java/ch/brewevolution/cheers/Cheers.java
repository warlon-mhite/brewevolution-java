package ch.brewevolution.cheers;

import ch.brewevolution.platform.Services;
import ch.brewevolution.util.ModTags;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Cheers: a player holding a drink presses a key and raises it, and everyone around sees it. Purely
 * a gesture: nothing is drunk, given or played. The client asks, the server checks and tells every
 * client that has the player in sight, the drinker's own included, and each client animates the arm
 * on its own ({@code cheers.client}).
 */
public final class Cheers {
	/** How long the gesture lasts, in ticks: up, held, down. */
	public static final int LENGTH = 28;
	/**
	 * The fewest ticks between two gestures the server passes on. Shorter than {@link #LENGTH}: a
	 * client asks again only once its own gesture is over, and the round trip must not make an honest
	 * second press look like spam. It only keeps a forged client from flooding its neighbours.
	 */
	static final int SERVER_GAP = 20;

	/** A hand travels as one byte: the main hand or not. */
	static final StreamCodec<ByteBuf, InteractionHand> HAND_CODEC = ByteBufCodecs.BOOL.map(
			main -> main ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND,
			hand -> hand == InteractionHand.MAIN_HAND);

	/** When each player's last gesture went out, in server ticks. Server thread only. */
	private static final Map<UUID, Integer> LAST = new HashMap<>();

	private Cheers() {
	}

	/** Declares the two payloads; both sides call it while the mod starts. */
	public static void registerPayloads() {
		Services.NETWORK.serverbound(CheersRequest.TYPE, CheersRequest.STREAM_CODEC, Cheers::onRequest);
		Services.NETWORK.clientbound(CheersGesture.TYPE, CheersGesture.STREAM_CODEC);
	}

	/** The hand a cheers would raise: the main hand if it holds a drink, else the off hand, else none. */
	public static @Nullable InteractionHand handToRaise(Player player) {
		for (InteractionHand hand : InteractionHand.values()) {
			if (holdsDrink(player, hand)) {
				return hand;
			}
		}
		return null;
	}

	public static boolean holdsDrink(Player player, InteractionHand hand) {
		return player.getItemInHand(hand).is(ModTags.Items.ALCOHOLIC_DRINKS);
	}

	/**
	 * Whether the player's arms are free to raise a glass: not drinking or otherwise using an item,
	 * not asleep, not swimming or gliding (the arms are posed for that), not a spectator.
	 */
	public static boolean armsFree(Player player) {
		return player.isAlive() && !player.isSpectator() && !player.isSleeping() && !player.isUsingItem()
				&& !player.isVisuallySwimming() && !player.isFallFlying();
	}

	/** The server's check of a client's request: never trust the client on what it holds. */
	private static void onRequest(CheersRequest request, ServerPlayer player) {
		if (!armsFree(player) || !holdsDrink(player, request.hand())) {
			return;
		}
		int now = player.level().getServer().getTickCount();
		// A tick count from an earlier run of an integrated server can be ahead of this one: such an
		// entry is stale, not recent.
		LAST.values().removeIf(then -> then > now || now - then >= SERVER_GAP);
		if (LAST.putIfAbsent(player.getUUID(), now) != null) {
			return;
		}
		Services.NETWORK.sendToTrackingAndSelf(player, new CheersGesture(player.getId(), request.hand()));
	}
}
