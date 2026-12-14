package ch.brewevolution.neoforge.client;

import ch.brewevolution.BrewevolutionClient;
import ch.brewevolution.neoforge.Pending;
import ch.brewevolution.platform.client.ClientRegistration;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Each of these has an event of its own on NeoForge, fired once while the client starts; the mod's
 * client registers in one pass ({@link BrewevolutionClient#init}). That pass runs at the first of these
 * events -- after the game's registries are done, so every block and menu type exists -- and each event
 * then takes what was left for it ({@link Pending}).
 */
public final class NeoForgeClientRegistration implements ClientRegistration {
	private final Pending<FMLClientSetupEvent> blockLayers = new Pending<>("block render layers");
	private final Pending<RegisterMenuScreensEvent> screens = new Pending<>("menu screens");
	private final Pending<RegisterKeyMappingsEvent> keys = new Pending<>("key mappings");
	private final Pending<EntityRenderersEvent.RegisterRenderers> renderers = new Pending<>("block entity renderers");
	private boolean registered;

	/** Listens for every event the client's registrations go to; called by the client's entry point. */
	void listen(IEventBus modBus) {
		modBus.addListener(FMLClientSetupEvent.class, event -> {
			init();
			// The render-layer table is a plain map, read off the render thread: written on the main one.
			event.enqueueWork(() -> blockLayers.handOver(event));
		});
		modBus.addListener(RegisterMenuScreensEvent.class, event -> init().screens.handOver(event));
		modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> init().renderers.handOver(event));
		// On 21.1 fired with the client hooks, after the menu screens' event.
		modBus.addListener(RegisterKeyMappingsEvent.class, event -> init().keys.handOver(event));
	}

	private synchronized NeoForgeClientRegistration init() {
		if (!registered) {
			registered = true;
			BrewevolutionClient.init();
		}
		return this;
	}

	@Override
	public void blockLayer(Block block, RenderType layer) {
		blockLayers.add(event -> ItemBlockRenderTypes.setRenderLayer(block, layer));
	}

	@Override
	public void keyMapping(KeyMapping key) {
		keys.add(event -> event.register(key));
	}

	@Override
	public void clientTick(Runnable work) {
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> work.run());
	}

	@Override
	public <T extends BlockEntity> void blockEntityRenderer(BlockEntityType<? extends T> type,
			BlockEntityRendererProvider<T> renderer) {
		renderers.add(event -> event.registerBlockEntityRenderer(type, renderer));
	}

	@Override
	public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void menuScreen(
			MenuType<? extends M> type, ScreenFactory<M, U> screen) {
		screens.add(event -> event.register(type, screen::create));
	}
}
