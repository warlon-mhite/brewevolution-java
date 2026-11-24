
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package ch.brewevolution.init;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.ArrayList;

import ch.brewevolution.block.VodkaGlassBlock;
import ch.brewevolution.block.VodkaBottleBlock;
import ch.brewevolution.block.SweetBerryLiqueurGlassBlock;
import ch.brewevolution.block.SweetBerryLiqueurBottleBlock;
import ch.brewevolution.block.RumGlassBlock;
import ch.brewevolution.block.RhumBottleBlock;
import ch.brewevolution.block.PressBlock;
import ch.brewevolution.block.PlancheAperoStage3Block;
import ch.brewevolution.block.PlancheAperoStage2Block;
import ch.brewevolution.block.PlancheAperoStage1Block;
import ch.brewevolution.block.PlancheAperoEmptyBlock;
import ch.brewevolution.block.PlancheAperoBlock;
import ch.brewevolution.block.MeadHornBlockBlock;
import ch.brewevolution.block.KvassMugBlockBlock;
import ch.brewevolution.block.JustAGlassBlock;
import ch.brewevolution.block.HopsCropStage7Block;
import ch.brewevolution.block.HopsCropStage6Block;
import ch.brewevolution.block.HopsCropStage5Block;
import ch.brewevolution.block.HopsCropStage4Block;
import ch.brewevolution.block.HopsCropStage3Block;
import ch.brewevolution.block.HopsCropStage2Block;
import ch.brewevolution.block.HopsCropStage1Block;
import ch.brewevolution.block.HopsCropStage0Block;
import ch.brewevolution.block.FullMugBlock;
import ch.brewevolution.block.EmptyMugBlock;
import ch.brewevolution.block.CidreBottleBlock;
import ch.brewevolution.block.CiderGlassBlock;
import ch.brewevolution.block.CalvadosGlassBlock;
import ch.brewevolution.block.CalvadosBottleBlock;
import ch.brewevolution.block.BeerSignOnWallBlock;
import ch.brewevolution.block.BeerSignBlock;
import ch.brewevolution.block.BeerBarrelBlock;
import ch.brewevolution.block.AlambicBlock;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class BrewevolutionModBlocks {
	private static final List<Block> REGISTRY = new ArrayList<>();
	public static final Block PLANCHE_APERO = register(new PlancheAperoBlock());
	public static final Block BEER_SIGN = register(new BeerSignBlock());
	public static final Block BEER_BARREL = register(new BeerBarrelBlock());
	public static final Block PRESS = register(new PressBlock());
	public static final Block ALAMBIC = register(new AlambicBlock());
	public static final Block EMPTY_MUG = register(new EmptyMugBlock());
	public static final Block JUST_A_GLASS = register(new JustAGlassBlock());
	public static final Block FULL_MUG = register(new FullMugBlock());
	public static final Block HOPS_CROP_STAGE_0 = register(new HopsCropStage0Block());
	public static final Block HOPS_CROP_STAGE_1 = register(new HopsCropStage1Block());
	public static final Block HOPS_CROP_STAGE_2 = register(new HopsCropStage2Block());
	public static final Block HOPS_CROP_STAGE_3 = register(new HopsCropStage3Block());
	public static final Block HOPS_CROP_STAGE_4 = register(new HopsCropStage4Block());
	public static final Block HOPS_CROP_STAGE_5 = register(new HopsCropStage5Block());
	public static final Block HOPS_CROP_STAGE_6 = register(new HopsCropStage6Block());
	public static final Block HOPS_CROP_STAGE_7 = register(new HopsCropStage7Block());
	public static final Block BEER_SIGN_ON_WALL = register(new BeerSignOnWallBlock());
	public static final Block PLANCHE_APERO_STAGE_1 = register(new PlancheAperoStage1Block());
	public static final Block PLANCHE_APERO_STAGE_2 = register(new PlancheAperoStage2Block());
	public static final Block PLANCHE_APERO_STAGE_3 = register(new PlancheAperoStage3Block());
	public static final Block PLANCHE_APERO_EMPTY = register(new PlancheAperoEmptyBlock());
	public static final Block CIDRE_BOTTLE = register(new CidreBottleBlock());
	public static final Block VODKA_BOTTLE = register(new VodkaBottleBlock());
	public static final Block RHUM_BOTTLE = register(new RhumBottleBlock());
	public static final Block SWEET_BERRY_LIQUEUR_BOTTLE = register(new SweetBerryLiqueurBottleBlock());
	public static final Block CIDER_GLASS = register(new CiderGlassBlock());
	public static final Block VODKA_GLASS = register(new VodkaGlassBlock());
	public static final Block RUM_GLASS = register(new RumGlassBlock());
	public static final Block SWEET_BERRY_LIQUEUR_GLASS = register(new SweetBerryLiqueurGlassBlock());
	public static final Block CALVADOS_BOTTLE = register(new CalvadosBottleBlock());
	public static final Block CALVADOS_GLASS = register(new CalvadosGlassBlock());
	public static final Block MEAD_HORN_BLOCK = register(new MeadHornBlockBlock());
	public static final Block KVASS_MUG_BLOCK = register(new KvassMugBlockBlock());

	private static Block register(Block block) {
		REGISTRY.add(block);
		return block;
	}

	@SubscribeEvent
	public static void registerBlocks(RegistryEvent.Register<Block> event) {
		event.getRegistry().registerAll(REGISTRY.toArray(new Block[0]));
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class ClientSideHandler {
		@SubscribeEvent
		public static void clientSetup(FMLClientSetupEvent event) {
			PlancheAperoBlock.registerRenderLayer();
			BeerSignBlock.registerRenderLayer();
			BeerBarrelBlock.registerRenderLayer();
			PressBlock.registerRenderLayer();
			AlambicBlock.registerRenderLayer();
			EmptyMugBlock.registerRenderLayer();
			JustAGlassBlock.registerRenderLayer();
			FullMugBlock.registerRenderLayer();
			HopsCropStage0Block.registerRenderLayer();
			HopsCropStage1Block.registerRenderLayer();
			HopsCropStage2Block.registerRenderLayer();
			HopsCropStage3Block.registerRenderLayer();
			HopsCropStage4Block.registerRenderLayer();
			HopsCropStage5Block.registerRenderLayer();
			HopsCropStage6Block.registerRenderLayer();
			HopsCropStage7Block.registerRenderLayer();
			BeerSignOnWallBlock.registerRenderLayer();
			PlancheAperoStage1Block.registerRenderLayer();
			PlancheAperoStage2Block.registerRenderLayer();
			PlancheAperoStage3Block.registerRenderLayer();
			PlancheAperoEmptyBlock.registerRenderLayer();
			CidreBottleBlock.registerRenderLayer();
			VodkaBottleBlock.registerRenderLayer();
			RhumBottleBlock.registerRenderLayer();
			SweetBerryLiqueurBottleBlock.registerRenderLayer();
			CiderGlassBlock.registerRenderLayer();
			VodkaGlassBlock.registerRenderLayer();
			RumGlassBlock.registerRenderLayer();
			SweetBerryLiqueurGlassBlock.registerRenderLayer();
			CalvadosBottleBlock.registerRenderLayer();
			CalvadosGlassBlock.registerRenderLayer();
			MeadHornBlockBlock.registerRenderLayer();
			KvassMugBlockBlock.registerRenderLayer();
		}
	}
}
