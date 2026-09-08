package ch.brewevolution.block;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.block.custom.AlambicBlock;
import ch.brewevolution.block.custom.AperoBoardBlock;
import ch.brewevolution.block.custom.BeerBarrelBlock;
import ch.brewevolution.block.custom.BeerSignBlock;
import ch.brewevolution.block.custom.BottleBlock;
import ch.brewevolution.block.custom.HopsCropBlock;
import ch.brewevolution.block.custom.PressBlock;
import ch.brewevolution.block.custom.VesselBlock;
import ch.brewevolution.component.ModComponents;
import ch.brewevolution.item.BottleItem;
import ch.brewevolution.item.DrinkableBlockItem;
import ch.brewevolution.item.ModFoodComponents;
import ch.brewevolution.item.ModItems;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class ModBlocks {
	/** Spirits and mead do not burp; only beer and cider ever did. */
	private static final float NO_BURP = 0f;

	/** Servings in a full bottle, spent one at a time by pouring into a glass. */
	public static final int BOTTLE_SERVINGS = 4;

	// --- empty vessels, registered first so the filled ones can hand them back on use ---
	public static final Block MUG = registerVessel("mug");
	public static final Block GLASS = registerVessel("glass");

	// --- filled vessels: drinking one returns the empty and applies intoxication ---
	public static final Block BEER_MUG = registerDrink("beer_mug", ModFoodComponents.BEER,
			ModFoodComponents.SIP, 15, MUG.asItem(), 0.35f);
	public static final Block KVASS_MUG = registerDrink("kvass_mug", ModFoodComponents.KVASS,
			ModFoodComponents.SIP, 5, MUG.asItem(), NO_BURP);
	public static final Block CIDER_GLASS = registerDrink("cider_glass", ModFoodComponents.CIDER,
			ModFoodComponents.SIP, 15, GLASS.asItem(), 0.10f);
	public static final Block CALVADOS_GLASS = registerDrink("calvados_glass", ModFoodComponents.CALVADOS,
			ModFoodComponents.NIP, 20, GLASS.asItem(), NO_BURP);
	public static final Block RUM_GLASS = registerDrink("rum_glass", ModFoodComponents.SPIRIT,
			ModFoodComponents.SHOT, 20, GLASS.asItem(), NO_BURP);
	public static final Block VODKA_GLASS = registerDrink("vodka_glass", ModFoodComponents.SPIRIT,
			ModFoodComponents.SHOT, 25, GLASS.asItem(), NO_BURP);
	public static final Block LIQUEUR_GLASS = registerDrink("liqueur_glass", ModFoodComponents.SPIRIT,
			ModFoodComponents.SHOT, 28, GLASS.asItem(), NO_BURP);

	// --- bottles: poured into glasses rather than drunk from, four servings each ---
	public static final Block CIDER_BOTTLE = registerBottle("cider_bottle", () -> CIDER_GLASS);
	public static final Block CALVADOS_BOTTLE = registerBottle("calvados_bottle", () -> CALVADOS_GLASS);
	public static final Block RUM_BOTTLE = registerBottle("rum_bottle", () -> RUM_GLASS);
	public static final Block VODKA_BOTTLE = registerBottle("vodka_bottle", () -> VODKA_GLASS);
	public static final Block LIQUEUR_BOTTLE = registerBottle("liqueur_bottle", () -> LIQUEUR_GLASS);

	public static final Block MEAD_HORN = registerDrink("mead_horn", ModFoodComponents.MEAD,
			ModFoodComponents.SIP, 18, ModItems.HORN, NO_BURP);

	// --- crop: eight states of one block, not eight blocks ---
	public static final Block HOPS_CROP = registerWithoutItem("hops_crop",
			settings -> new HopsCropBlock(settings.noCollision().ticksRandomly().breakInstantly()
					.sounds(BlockSoundGroup.CROP).pistonBehavior(PistonBehavior.DESTROY)));

	/**
	 * The seed item lives here rather than in {@link ModItems} on purpose: the filled vessels need
	 * {@code ModItems.HORN} while they are being registered, so the dependency between the two
	 * classes has to point one way only or static initialisation deadlocks on a half-built class.
	 */
	public static final Item HOPS_SEEDS = Registry.register(Registries.ITEM, Brewevolution.id("hops_seeds"),
			new BlockItem(HOPS_CROP, new Item.Settings()
					.registryKey(RegistryKey.of(RegistryKeys.ITEM, Brewevolution.id("hops_seeds")))));

	// --- machines ---
	public static final Block BEER_BARREL = register("beer_barrel",
			settings -> new BeerBarrelBlock(settings.strength(2.5f).nonOpaque().sounds(BlockSoundGroup.WOOD)));
	public static final Block ALAMBIC = register("alambic",
			settings -> new AlambicBlock(settings.strength(3.5f).requiresTool().nonOpaque()
					.sounds(BlockSoundGroup.METAL)));
	public static final Block PRESS = register("press",
			settings -> new PressBlock(settings.strength(2.5f).nonOpaque().sounds(BlockSoundGroup.WOOD)));

	// --- furniture ---
	public static final Block APERO_BOARD = register("apero_board",
			settings -> new AperoBoardBlock(settings.strength(0.5f).nonOpaque().sounds(BlockSoundGroup.WOOD)));
	public static final Block BEER_SIGN = register("beer_sign",
			settings -> new BeerSignBlock(settings.strength(1f).nonOpaque().sounds(BlockSoundGroup.WOOD)));

	// ------------------------------------------------------------------------------------------

	private static Block registerVessel(String name) {
		return register(name, settings -> new VesselBlock(vesselSettings(settings)));
	}

	/**
	 * A full bottle: four servings, poured one at a time into a placed glass. The servings ride on
	 * durability, which shows the level in the slot and keeps bottles unstackable — a stack sharing
	 * one counter is how the original quietly destroyed 63 bottles at a time.
	 */
	private static Block registerBottle(String name, Supplier<Block> filledGlass) {
		Block block = new BottleBlock(vesselSettings(settings(name)), filledGlass);
		Item.Settings itemSettings = itemSettings(name).maxDamage(BOTTLE_SERVINGS);
		Registry.register(Registries.ITEM, Brewevolution.id(name), new BottleItem(block, itemSettings));
		return Registry.register(Registries.BLOCK, Brewevolution.id(name), block);
	}

	private static AbstractBlock.Settings vesselSettings(AbstractBlock.Settings settings) {
		return settings.strength(0.3f).nonOpaque().sounds(BlockSoundGroup.GLASS);
	}

	/**
	 * A filled vessel. The block is placeable furniture; its item is drinkable and converts back
	 * into {@code empty} when finished, which is how the mug survives being drunk from.
	 */
	private static Block registerDrink(String name, FoodComponent food, ConsumableComponent consumable,
			int alcoholStrength, Item empty, float burpChance) {
		Block block = new VesselBlock(vesselSettings(settings(name)));
		Item.Settings itemSettings = itemSettings(name)
				.food(food, consumable)
				.component(ModComponents.BURP_CHANCE, burpChance)
				.useRemainder(empty)
				.component(ModComponents.ALCOHOL_STRENGTH, alcoholStrength)
				// Stackable, because a barrel serves a round rather than a single mug. The original
				// made every drink unstackable; that is the one place the port's batch output is
				// worth the divergence, and the cost per drink is unchanged.
				.maxCount(16);
		Registry.register(Registries.ITEM, Brewevolution.id(name), new DrinkableBlockItem(block, itemSettings));
		return Registry.register(Registries.BLOCK, Brewevolution.id(name), block);
	}

	private static Block register(String name, Function<AbstractBlock.Settings, Block> factory) {
		Block block = factory.apply(settings(name));
		registerBlockItem(name, block, UnaryOperator.identity());
		return Registry.register(Registries.BLOCK, Brewevolution.id(name), block);
	}

	private static Block registerWithoutItem(String name, Function<AbstractBlock.Settings, Block> factory) {
		return Registry.register(Registries.BLOCK, Brewevolution.id(name),
				factory.apply(settings(name)));
	}

	private static AbstractBlock.Settings settings(String name) {
		return AbstractBlock.Settings.create()
				.registryKey(RegistryKey.of(RegistryKeys.BLOCK, Brewevolution.id(name)));
	}

	private static void registerBlockItem(String name, Block block, UnaryOperator<Item.Settings> extra) {
		Registry.register(Registries.ITEM, Brewevolution.id(name),
				new BlockItem(block, extra.apply(itemSettings(name))));
	}

	private static Item.Settings itemSettings(String name) {
		return new Item.Settings()
				.useBlockPrefixedTranslationKey()
				.registryKey(RegistryKey.of(RegistryKeys.ITEM, Brewevolution.id(name)));
	}

	public static void registerBlocks() {
	}
}
