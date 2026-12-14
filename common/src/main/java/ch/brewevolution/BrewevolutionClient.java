package ch.brewevolution;

import ch.brewevolution.block.ModBlocks;
import ch.brewevolution.block.entity.ModBlockEntities;
import ch.brewevolution.cheers.client.CheersKey;
import ch.brewevolution.screen.MachineScreen;
import ch.brewevolution.screen.ModScreenHandlers;
import ch.brewevolution.platform.client.ClientServices;
import ch.brewevolution.render.DrinkSurfaceModel;
import ch.brewevolution.render.DrinkSurfaceRenderer;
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

		// Full mugs and horns set down keep moving: surface, foam and a drop, drawn over the block model.
		ClientServices.CLIENT.blockEntityRenderer(ModBlockEntities.FILLED_MUG,
				context -> new DrinkSurfaceRenderer<>(DrinkSurfaceModel.mug()));
		ClientServices.CLIENT.blockEntityRenderer(ModBlockEntities.MEAD_HORN,
				context -> new DrinkSurfaceRenderer<>(DrinkSurfaceModel.horn()));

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
