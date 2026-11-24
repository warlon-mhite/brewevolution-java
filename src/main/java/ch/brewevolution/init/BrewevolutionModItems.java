
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package ch.brewevolution.init;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.BlockItem;

import java.util.List;
import java.util.ArrayList;

import ch.brewevolution.item.VodkaGlassItemItem;
import ch.brewevolution.item.VodkaBottleItemItem;
import ch.brewevolution.item.RumGlassItemItem;
import ch.brewevolution.item.RumBottleItemItem;
import ch.brewevolution.item.MollassesItem;
import ch.brewevolution.item.MeadHornItem;
import ch.brewevolution.item.LiqueurGlassItemItem;
import ch.brewevolution.item.LiqueurBottleItemItem;
import ch.brewevolution.item.KvassMugItem;
import ch.brewevolution.item.HornItemItem;
import ch.brewevolution.item.HopsSeedsItem;
import ch.brewevolution.item.HopsItem;
import ch.brewevolution.item.FullMugItemItem;
import ch.brewevolution.item.FullDriedBreadItem;
import ch.brewevolution.item.EmptyBottleItem;
import ch.brewevolution.item.DriedBreadItem;
import ch.brewevolution.item.CrushedAppleItem;
import ch.brewevolution.item.CiderGlassItemItem;
import ch.brewevolution.item.CiderBottleItemItem;
import ch.brewevolution.item.CheeseItem;
import ch.brewevolution.item.CalvadosGlassItemItem;
import ch.brewevolution.item.CalvadosBottleItemItem;
import ch.brewevolution.item.AppleJuiceBucketItem;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class BrewevolutionModItems {
	private static final List<Item> REGISTRY = new ArrayList<>();
	public static final Item HOPS_SEEDS = register(new HopsSeedsItem());
	public static final Item HOPS = register(new HopsItem());
	public static final Item FULL_DRIED_BREAD = register(new FullDriedBreadItem());
	public static final Item DRIED_BREAD = register(new DriedBreadItem());
	public static final Item MOLLASSES = register(new MollassesItem());
	public static final Item CHEESE = register(new CheeseItem());
	public static final Item APPLE_JUICE_BUCKET = register(new AppleJuiceBucketItem());
	public static final Item CRUSHED_APPLE = register(new CrushedAppleItem());
	public static final Item PLANCHE_APERO = register(BrewevolutionModBlocks.PLANCHE_APERO, BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB);
	public static final Item BEER_SIGN = register(BrewevolutionModBlocks.BEER_SIGN, BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB);
	public static final Item BEER_BARREL = register(BrewevolutionModBlocks.BEER_BARREL, BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB);
	public static final Item PRESS = register(BrewevolutionModBlocks.PRESS, BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB);
	public static final Item ALAMBIC = register(BrewevolutionModBlocks.ALAMBIC, BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB);
	public static final Item EMPTY_MUG = register(BrewevolutionModBlocks.EMPTY_MUG, BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB);
	public static final Item HORN_ITEM = register(new HornItemItem());
	public static final Item EMPTY_BOTTLE = register(new EmptyBottleItem());
	public static final Item FULL_MUG_ITEM = register(new FullMugItemItem());
	public static final Item KVASS_MUG = register(new KvassMugItem());
	public static final Item MEAD_HORN = register(new MeadHornItem());
	public static final Item CIDER_GLASS_ITEM = register(new CiderGlassItemItem());
	public static final Item CALVADOS_GLASS_ITEM = register(new CalvadosGlassItemItem());
	public static final Item VODKA_GLASS_ITEM = register(new VodkaGlassItemItem());
	public static final Item LIQUEUR_GLASS_ITEM = register(new LiqueurGlassItemItem());
	public static final Item RUM_GLASS_ITEM = register(new RumGlassItemItem());
	public static final Item JUST_A_GLASS = register(BrewevolutionModBlocks.JUST_A_GLASS, BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB);
	public static final Item CIDER_BOTTLE_ITEM = register(new CiderBottleItemItem());
	public static final Item CALVADOS_BOTTLE_ITEM = register(new CalvadosBottleItemItem());
	public static final Item VODKA_BOTTLE_ITEM = register(new VodkaBottleItemItem());
	public static final Item LIQUEUR_BOTTLE_ITEM = register(new LiqueurBottleItemItem());
	public static final Item RUM_BOTTLE_ITEM = register(new RumBottleItemItem());
	public static final Item FULL_MUG = register(BrewevolutionModBlocks.FULL_MUG, null);
	public static final Item HOPS_CROP_STAGE_0 = register(BrewevolutionModBlocks.HOPS_CROP_STAGE_0, null);
	public static final Item HOPS_CROP_STAGE_1 = register(BrewevolutionModBlocks.HOPS_CROP_STAGE_1, null);
	public static final Item HOPS_CROP_STAGE_2 = register(BrewevolutionModBlocks.HOPS_CROP_STAGE_2, null);
	public static final Item HOPS_CROP_STAGE_3 = register(BrewevolutionModBlocks.HOPS_CROP_STAGE_3, null);
	public static final Item HOPS_CROP_STAGE_4 = register(BrewevolutionModBlocks.HOPS_CROP_STAGE_4, null);
	public static final Item HOPS_CROP_STAGE_5 = register(BrewevolutionModBlocks.HOPS_CROP_STAGE_5, null);
	public static final Item HOPS_CROP_STAGE_6 = register(BrewevolutionModBlocks.HOPS_CROP_STAGE_6, null);
	public static final Item HOPS_CROP_STAGE_7 = register(BrewevolutionModBlocks.HOPS_CROP_STAGE_7, null);
	public static final Item BEER_SIGN_ON_WALL = register(BrewevolutionModBlocks.BEER_SIGN_ON_WALL, null);
	public static final Item PLANCHE_APERO_STAGE_1 = register(BrewevolutionModBlocks.PLANCHE_APERO_STAGE_1, null);
	public static final Item PLANCHE_APERO_STAGE_2 = register(BrewevolutionModBlocks.PLANCHE_APERO_STAGE_2, null);
	public static final Item PLANCHE_APERO_STAGE_3 = register(BrewevolutionModBlocks.PLANCHE_APERO_STAGE_3, null);
	public static final Item PLANCHE_APERO_EMPTY = register(BrewevolutionModBlocks.PLANCHE_APERO_EMPTY, null);
	public static final Item CIDRE_BOTTLE = register(BrewevolutionModBlocks.CIDRE_BOTTLE, null);
	public static final Item VODKA_BOTTLE = register(BrewevolutionModBlocks.VODKA_BOTTLE, null);
	public static final Item RHUM_BOTTLE = register(BrewevolutionModBlocks.RHUM_BOTTLE, null);
	public static final Item SWEET_BERRY_LIQUEUR_BOTTLE = register(BrewevolutionModBlocks.SWEET_BERRY_LIQUEUR_BOTTLE, null);
	public static final Item CIDER_GLASS = register(BrewevolutionModBlocks.CIDER_GLASS, null);
	public static final Item VODKA_GLASS = register(BrewevolutionModBlocks.VODKA_GLASS, null);
	public static final Item RUM_GLASS = register(BrewevolutionModBlocks.RUM_GLASS, null);
	public static final Item SWEET_BERRY_LIQUEUR_GLASS = register(BrewevolutionModBlocks.SWEET_BERRY_LIQUEUR_GLASS, null);
	public static final Item CALVADOS_BOTTLE = register(BrewevolutionModBlocks.CALVADOS_BOTTLE, null);
	public static final Item CALVADOS_GLASS = register(BrewevolutionModBlocks.CALVADOS_GLASS, null);
	public static final Item MEAD_HORN_BLOCK = register(BrewevolutionModBlocks.MEAD_HORN_BLOCK, null);
	public static final Item KVASS_MUG_BLOCK = register(BrewevolutionModBlocks.KVASS_MUG_BLOCK, null);

	private static Item register(Item item) {
		REGISTRY.add(item);
		return item;
	}

	private static Item register(Block block, CreativeModeTab tab) {
		return register(new BlockItem(block, new Item.Properties().tab(tab)).setRegistryName(block.getRegistryName()));
	}

	@SubscribeEvent
	public static void registerItems(RegistryEvent.Register<Item> event) {
		event.getRegistry().registerAll(REGISTRY.toArray(new Item[0]));
	}
}
