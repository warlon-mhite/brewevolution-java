package ch.brewevolution.platform.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * What the client registers to draw the mod: each loader has its own place for every one of these,
 * and some are only open while the loader says so. Called once, while the client starts.
 */
public interface ClientRegistration {

	/** Draws {@code block} in {@code layer} rather than solid — cut-out holes, see-through glass. */
	void blockLayer(Block block, ChunkSectionLayer layer);

	/** What draws a block entity of {@code type} on top of its block model. */
	<T extends BlockEntity, S extends BlockEntityRenderState> void blockEntityRenderer(
			BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> renderer);

	/** The screen a menu of {@code type} opens on the client. Vanilla's own registration is private. */
	<M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void menuScreen(
			MenuType<? extends M> type, ScreenFactory<M, U> screen);

	/**
	 * A category of its own in Controls, made and registered here: Fabric sorts it among the modded
	 * ones as {@link KeyMapping.Category#register} adds it, NeoForge wants it handed to its key event.
	 */
	KeyMapping.Category keyCategory(Identifier id);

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
