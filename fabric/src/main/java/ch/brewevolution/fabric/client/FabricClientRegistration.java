package ch.brewevolution.fabric.client;

import ch.brewevolution.platform.client.ClientRegistration;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class FabricClientRegistration implements ClientRegistration {
	@Override
	public void blockLayer(Block block, ChunkSectionLayer layer) {
		BlockRenderLayerMap.putBlock(block, layer);
	}

	/** Vanilla's own table, which Fabric API opens to mods. */
	@Override
	public <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntityRenderer(
			BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> renderer) {
		BlockEntityRenderers.register(type, renderer);
	}

	@Override
	public KeyMapping.Category keyCategory(Identifier id) {
		return KeyMapping.Category.register(id);
	}

	@Override
	public void keyMapping(KeyMapping key) {
		KeyBindingHelper.registerKeyBinding(key);
	}

	@Override
	public void clientTick(Runnable work) {
		ClientTickEvents.END_CLIENT_TICK.register(client -> work.run());
	}

	@Override
	public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void menuScreen(
			MenuType<? extends M> type, ScreenFactory<M, U> screen) {
		MenuScreens.register(type, screen::create);
	}
}
