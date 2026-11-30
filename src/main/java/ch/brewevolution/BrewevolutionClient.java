package ch.brewevolution;

import ch.brewevolution.block.ModBlocks;
import ch.brewevolution.screen.MachineScreen;
import ch.brewevolution.screen.ModScreenHandlers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;

/**
 * Client-only wiring. Anything registered here would crash a dedicated server if it were put in the
 * common initializer instead.
 */
public class BrewevolutionClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(ModScreenHandlers.MACHINE, MachineScreen::new);

		// Glassware and the crop are see-through; without a cutout layer they render opaque.
		BlockRenderLayerMap.putBlock(ModBlocks.HOPS_CROP, ChunkSectionLayer.CUTOUT);
		for (Block block : new Block[]{
				ModBlocks.MUG, ModBlocks.GLASS, ModBlocks.BEER_MUG, ModBlocks.KVASS_MUG, ModBlocks.MEAD_HORN,
				ModBlocks.CIDER_GLASS, ModBlocks.CALVADOS_GLASS, ModBlocks.RUM_GLASS, ModBlocks.VODKA_GLASS,
				ModBlocks.LIQUEUR_GLASS, ModBlocks.CIDER_BOTTLE, ModBlocks.CALVADOS_BOTTLE, ModBlocks.RUM_BOTTLE,
				ModBlocks.VODKA_BOTTLE, ModBlocks.LIQUEUR_BOTTLE, ModBlocks.ALAMBIC, ModBlocks.PRESS,
				ModBlocks.BEER_SIGN, ModBlocks.APERO_BOARD}) {
			BlockRenderLayerMap.putBlock(block, ChunkSectionLayer.CUTOUT);
		}
	}
}
