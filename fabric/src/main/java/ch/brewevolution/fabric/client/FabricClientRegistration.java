package ch.brewevolution.fabric.client;

import ch.brewevolution.platform.client.ClientRegistration;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;

public final class FabricClientRegistration implements ClientRegistration {
	@Override
	public void blockLayer(Block block, ChunkSectionLayer layer) {
		BlockRenderLayerMap.putBlock(block, layer);
	}

	@Override
	public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void menuScreen(
			MenuType<? extends M> type, ScreenFactory<M, U> screen) {
		MenuScreens.register(type, screen::create);
	}
}
