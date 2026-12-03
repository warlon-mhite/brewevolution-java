package ch.brewevolution.platform.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;

/**
 * What the client registers to draw the mod: each loader has its own place for every one of these,
 * and some are only open while the loader says so. Called once, while the client starts.
 */
public interface ClientRegistration {

	/** Draws {@code block} in {@code layer} rather than solid — cut-out holes, see-through glass. */
	void blockLayer(Block block, RenderType layer);

	/** The screen a menu of {@code type} opens on the client. Vanilla's own registration is private. */
	<M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void menuScreen(
			MenuType<? extends M> type, ScreenFactory<M, U> screen);

	/** A key players can rebind in Controls; it must be made before the game reads its options. */
	void keyMapping(KeyMapping key);

	/** Runs {@code work} at the end of every client tick, in a world or not. */
	void clientTick(Runnable work);

	/** A menu screen's constructor. Vanilla's own interface for it is not public. */
	@FunctionalInterface
	interface ScreenFactory<M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> {
		U create(M menu, Inventory inventory, Component title);
	}
}
