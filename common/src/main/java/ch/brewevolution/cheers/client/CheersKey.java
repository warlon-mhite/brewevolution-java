package ch.brewevolution.cheers.client;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.cheers.Cheers;
import ch.brewevolution.cheers.CheersGesture;
import ch.brewevolution.cheers.CheersRequest;
import ch.brewevolution.platform.client.ClientServices;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;

/**
 * The cheers key: K by default, in a Brewevolution category of Controls. K is free in vanilla and in
 * the usual emote, backpack and recipe-viewer mods; players rebind it there.
 */
public final class CheersKey {
	/** A category is a lang key here; both loaders file one they have not seen among the modded ones. */
	public static final String CATEGORY = "key.category." + Brewevolution.MOD_ID + ".main";
	public static final KeyMapping KEY = new KeyMapping("key.brewevolution.cheers", InputConstants.KEY_K, CATEGORY);

	private CheersKey() {
	}

	/** The key, the tick that reads it, and what the client does when the server says someone raised a glass. */
	public static void register() {
		ClientServices.CLIENT.keyMapping(KEY);
		ClientServices.CLIENT.clientTick(CheersKey::tick);
		ClientServices.NETWORK.receive(CheersGesture.TYPE, CheersAnimations::start);
	}

	private static void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		CheersAnimations.tick(minecraft);
		boolean pressed = false;
		while (KEY.consumeClick()) {
			pressed = true;
		}
		LocalPlayer player = minecraft.player;
		if (!pressed || player == null || minecraft.screen != null) {
			return;
		}
		InteractionHand hand = Cheers.handToRaise(player);
		// The server checks all of this again; asking only when it would agree saves the packet. A
		// glass already raised finishes its gesture first.
		if (hand != null && Cheers.armsFree(player) && !CheersAnimations.isRaising(player.getId())) {
			ClientServices.NETWORK.send(new CheersRequest(hand));
		}
	}
}
