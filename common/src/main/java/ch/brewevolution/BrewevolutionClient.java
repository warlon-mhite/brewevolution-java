package ch.brewevolution;

import ch.brewevolution.block.ModBlocks;
import ch.brewevolution.cheers.client.CheersKey;
import ch.brewevolution.screen.MachineScreen;
import ch.brewevolution.screen.ModScreenHandlers;
import ch.brewevolution.platform.client.ClientServices;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;

/**
 * Client-only wiring. Anything registered here would crash a dedicated server if it were put in the
 * common initializer instead. Each loader's client entry point calls {@link #init()} once.
 */
public final class BrewevolutionClient {
	private BrewevolutionClient() {
	}

	public static void init() {
		ClientServices.CLIENT.menuScreen(ModScreenHandlers.MACHINE, MachineScreen::new);
		CheersKey.register();

		// Glassware and the crop are see-through; without a cutout layer they render opaque.
		ClientServices.CLIENT.blockLayer(ModBlocks.HOPS_CROP, ChunkSectionLayer.CUTOUT);
		for (Block block : new Block[]{
				ModBlocks.MUG, ModBlocks.GLASS, ModBlocks.BEER_MUG, ModBlocks.KVASS_MUG, ModBlocks.MEAD_HORN,
				ModBlocks.CIDER_GLASS, ModBlocks.CALVADOS_GLASS, ModBlocks.RUM_GLASS, ModBlocks.VODKA_GLASS,
				ModBlocks.LIQUEUR_GLASS, ModBlocks.CIDER_BOTTLE, ModBlocks.CALVADOS_BOTTLE, ModBlocks.RUM_BOTTLE,
				ModBlocks.VODKA_BOTTLE, ModBlocks.LIQUEUR_BOTTLE, ModBlocks.PRESS,
				ModBlocks.BEER_SIGN, ModBlocks.APERO_BOARD}) {
			ClientServices.CLIENT.blockLayer(block, ChunkSectionLayer.CUTOUT);
		}
		for (Block alambic : ModBlocks.ALAMBICS) {
			ClientServices.CLIENT.blockLayer(alambic, ChunkSectionLayer.CUTOUT);
		}
	}
}
