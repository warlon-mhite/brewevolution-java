package ch.brewevolution;

import ch.brewevolution.block.ModBlocks;
import ch.brewevolution.block.entity.ModBlockEntities;
import ch.brewevolution.cheers.client.CheersKey;
import ch.brewevolution.screen.MachineScreen;
import ch.brewevolution.screen.ModScreenHandlers;
import ch.brewevolution.platform.client.ClientServices;
import ch.brewevolution.render.DrinkSurfaceModel;
import ch.brewevolution.render.DrinkSurfaceRenderer;
import net.minecraft.client.renderer.RenderType;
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

		// Models with holes in them are cut out; without a layer they would render their holes opaque.
		Block[] cutout = {
				ModBlocks.HOPS_CROP, ModBlocks.MUG, ModBlocks.BEER_MUG, ModBlocks.KVASS_MUG, ModBlocks.MEAD_HORN,
				ModBlocks.PRESS, ModBlocks.BEER_SIGN, ModBlocks.APERO_BOARD};
		for (Block block : cutout) {
			ClientServices.CLIENT.blockLayer(block, RenderType.cutout());
		}
		// Glasses and clear bottles are drawn in half-transparent glass (alpha 0.1-0.5), which the cutout layer
		// throws away whole: only the rims and the drink would be left floating. The translucent layer blends it,
		// as vanilla's stained glass, and the item follows its block's layer, so held and inventory glasses too.
		Block[] translucent = {
				ModBlocks.GLASS, ModBlocks.CIDER_GLASS, ModBlocks.CALVADOS_GLASS, ModBlocks.RUM_GLASS,
				ModBlocks.VODKA_GLASS, ModBlocks.LIQUEUR_GLASS, ModBlocks.CIDER_BOTTLE, ModBlocks.CALVADOS_BOTTLE,
				ModBlocks.RUM_BOTTLE, ModBlocks.VODKA_BOTTLE, ModBlocks.LIQUEUR_BOTTLE};
		for (Block block : translucent) {
			ClientServices.CLIENT.blockLayer(block, RenderType.translucent());
		}
		for (Block alambic : ModBlocks.ALAMBICS) {
			ClientServices.CLIENT.blockLayer(alambic, RenderType.cutout());
		}
	}
}
