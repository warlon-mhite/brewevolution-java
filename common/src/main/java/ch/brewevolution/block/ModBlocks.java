package ch.brewevolution.block;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.block.custom.AlambicBlock;
import ch.brewevolution.block.custom.AperoBoardBlock;
import ch.brewevolution.block.custom.BeerBarrelBlock;
import ch.brewevolution.block.custom.BeerSignBlock;
import ch.brewevolution.block.custom.BottleBlock;
import ch.brewevolution.block.custom.FilledMugBlock;
import ch.brewevolution.block.custom.HopsCropBlock;
import ch.brewevolution.block.custom.MeadHornBlock;
import ch.brewevolution.block.custom.PressBlock;
import ch.brewevolution.block.custom.VesselBlock;
import ch.brewevolution.block.custom.WeatheringAlambicBlock;
import ch.brewevolution.component.ModComponents;
import ch.brewevolution.item.BottleItem;
import ch.brewevolution.item.DrinkableBlockItem;
import ch.brewevolution.item.MeadHornItem;
import ch.brewevolution.item.ModFoodComponents;
import ch.brewevolution.item.ModItems;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class ModBlocks {
	/** Spirits and mead do not burp; only beer and cider ever did. */
	private static final float NO_BURP = 0f;

	/** Servings in a full bottle, spent one at a time by pouring into a glass. */
	public static final int BOTTLE_SERVINGS = 4;

	// --- empty vessels, registered first so the filled ones can hand them back on use ---
	public static final Block MUG = registerVessel("mug");
	public static final Block GLASS = registerVessel("glass");

	// --- filled vessels: drinking one returns the empty and applies intoxication ---
	// Set down, a full mug keeps moving: its surface and foam are drawn by the client (FilledMugBlock).
	public static final Block BEER_MUG = registerDrink("beer_mug", FilledMugBlock::new, ModFoodComponents.BEER,
			ModFoodComponents.SIP, 15, MUG.asItem(), 0.35f);
	public static final Block KVASS_MUG = registerDrink("kvass_mug", FilledMugBlock::new, ModFoodComponents.KVASS,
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

	/**
	 * Served in a vanilla goat horn: the barrel keeps the horn it was given on the drink, and the
	 * last of its two servings hands that horn back ({@link MeadHornItem}). Placed, it keeps both.
	 */
	public static final Block MEAD_HORN = registerMeadHorn("mead_horn");

	// --- crop: eight states of one block, not eight blocks ---
	public static final Block HOPS_CROP = registerWithoutItem("hops_crop",
			settings -> new HopsCropBlock(settings.noCollision().randomTicks().instabreak()
					.sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)));

	/**
	 * The seed item lives here, beside its crop, rather than in {@link ModItems}. Nothing here reads
	 * {@code ModItems} while this class loads; keep it that way. If each holder needed the other
	 * during static initialisation, whichever loaded second would see a half-built class, and two
	 * threads loading them at once would deadlock.
	 */
	public static final Item HOPS_SEEDS = Registry.register(BuiltInRegistries.ITEM, Brewevolution.id("hops_seeds"),
			new BlockItem(HOPS_CROP, new Item.Properties()
					.setId(ResourceKey.create(Registries.ITEM, Brewevolution.id("hops_seeds")))));

	// --- machines ---
	public static final Block BEER_BARREL = register("beer_barrel",
			settings -> new BeerBarrelBlock(settings.strength(2.5f).noOcclusion().sound(SoundType.WOOD)));
	// The alambic is copper and ages as vanilla's copper chest does: four stages, each with a waxed twin,
	// with the chest's map colours, hardness and sound. "alambic" stays the bright one, the id old worlds hold.
	public static final Block ALAMBIC = registerAlambic("alambic", WeatheringCopper.WeatherState.UNAFFECTED,
			MapColor.COLOR_ORANGE, true);
	public static final Block EXPOSED_ALAMBIC = registerAlambic("exposed_alambic",
			WeatheringCopper.WeatherState.EXPOSED, MapColor.TERRACOTTA_LIGHT_GRAY, true);
	public static final Block WEATHERED_ALAMBIC = registerAlambic("weathered_alambic",
			WeatheringCopper.WeatherState.WEATHERED, MapColor.WARPED_STEM, true);
	public static final Block OXIDIZED_ALAMBIC = registerAlambic("oxidized_alambic",
			WeatheringCopper.WeatherState.OXIDIZED, MapColor.WARPED_NYLIUM, true);
	public static final Block WAXED_ALAMBIC = registerAlambic("waxed_alambic",
			WeatheringCopper.WeatherState.UNAFFECTED, MapColor.COLOR_ORANGE, false);
	public static final Block WAXED_EXPOSED_ALAMBIC = registerAlambic("waxed_exposed_alambic",
			WeatheringCopper.WeatherState.EXPOSED, MapColor.TERRACOTTA_LIGHT_GRAY, false);
	public static final Block WAXED_WEATHERED_ALAMBIC = registerAlambic("waxed_weathered_alambic",
			WeatheringCopper.WeatherState.WEATHERED, MapColor.WARPED_STEM, false);
	public static final Block WAXED_OXIDIZED_ALAMBIC = registerAlambic("waxed_oxidized_alambic",
			WeatheringCopper.WeatherState.OXIDIZED, MapColor.WARPED_NYLIUM, false);

	/** Every alambic, unwaxed stages first and then their waxed twins, in ageing order. */
	public static final Block[] ALAMBICS = {ALAMBIC, EXPOSED_ALAMBIC, WEATHERED_ALAMBIC, OXIDIZED_ALAMBIC,
			WAXED_ALAMBIC, WAXED_EXPOSED_ALAMBIC, WAXED_WEATHERED_ALAMBIC, WAXED_OXIDIZED_ALAMBIC};
	public static final Block PRESS = register("press",
			settings -> new PressBlock(settings.strength(2.5f).noOcclusion().sound(SoundType.WOOD)));

	// --- furniture ---
	public static final Block APERO_BOARD = register("apero_board",
			settings -> new AperoBoardBlock(settings.strength(0.5f).noOcclusion().sound(SoundType.WOOD)));
	public static final Block BEER_SIGN = register("beer_sign",
			settings -> new BeerSignBlock(settings.strength(1f).noOcclusion().sound(SoundType.WOOD)));

	// ------------------------------------------------------------------------------------------

	private static Block registerAlambic(String name, WeatheringCopper.WeatherState stage, MapColor color,
			boolean weathers) {
		return register(name, settings -> {
			settings.mapColor(color).strength(3.0f, 6.0f).requiresCorrectToolForDrops().noOcclusion()
					.sound(SoundType.COPPER);
			return weathers ? new WeatheringAlambicBlock(stage, settings) : new AlambicBlock(stage, settings);
		});
	}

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
		Item.Properties itemSettings = itemSettings(name).durability(BOTTLE_SERVINGS);
		Registry.register(BuiltInRegistries.ITEM, Brewevolution.id(name), new BottleItem(block, itemSettings));
		return Registry.register(BuiltInRegistries.BLOCK, Brewevolution.id(name), block);
	}

	private static BlockBehaviour.Properties vesselSettings(BlockBehaviour.Properties settings) {
		return settings.strength(0.3f).noOcclusion().sound(SoundType.GLASS);
	}

	/**
	 * A filled vessel. The block is placeable furniture; its item is drinkable and converts back
	 * into {@code empty} when finished, which is how the mug survives being drunk from.
	 */
	private static Block registerDrink(String name, FoodProperties food, Consumable consumable,
			int alcoholStrength, Item empty, float burpChance) {
		return registerDrink(name, VesselBlock::new, food, consumable, alcoholStrength, empty, burpChance);
	}

	private static Block registerDrink(String name, Function<BlockBehaviour.Properties, Block> factory,
			FoodProperties food, Consumable consumable, int alcoholStrength, Item empty, float burpChance) {
		Block block = factory.apply(vesselSettings(settings(name)));
		Item.Properties itemSettings = itemSettings(name)
				.food(food, consumable)
				.component(ModComponents.BURP_CHANCE, burpChance)
				.usingConvertsTo(empty)
				.component(ModComponents.ALCOHOL_STRENGTH, alcoholStrength)
				// Stackable, because a barrel serves a round rather than a single mug. The original
				// made every drink unstackable; that is the one place the port's batch output is
				// worth the divergence, and the cost per drink is unchanged.
				.stacksTo(16);
		Registry.register(BuiltInRegistries.ITEM, Brewevolution.id(name), new DrinkableBlockItem(block, itemSettings));
		return Registry.register(BuiltInRegistries.BLOCK, Brewevolution.id(name), block);
	}

	/**
	 * A drink served in a goat horn: one horn, two servings, the horn back after the last. It does
	 * not stack, as the goat horn does not, and it hands back no fixed empty, since the horn it
	 * returns is the one stored on it.
	 */
	private static Block registerMeadHorn(String name) {
		Block block = new MeadHornBlock(vesselSettings(settings(name)));
		Item.Properties itemSettings = itemSettings(name)
				.food(ModFoodComponents.MEAD, ModFoodComponents.SIP)
				.component(ModComponents.BURP_CHANCE, NO_BURP)
				.component(ModComponents.ALCOHOL_STRENGTH, 18);
		Registry.register(BuiltInRegistries.ITEM, Brewevolution.id(name), new MeadHornItem(block, itemSettings));
		return Registry.register(BuiltInRegistries.BLOCK, Brewevolution.id(name), block);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory) {
		Block block = factory.apply(settings(name));
		registerBlockItem(name, block, UnaryOperator.identity());
		return Registry.register(BuiltInRegistries.BLOCK, Brewevolution.id(name), block);
	}

	private static Block registerWithoutItem(String name, Function<BlockBehaviour.Properties, Block> factory) {
		return Registry.register(BuiltInRegistries.BLOCK, Brewevolution.id(name),
				factory.apply(settings(name)));
	}

	private static BlockBehaviour.Properties settings(String name) {
		return BlockBehaviour.Properties.of()
				.setId(ResourceKey.create(Registries.BLOCK, Brewevolution.id(name)));
	}

	private static void registerBlockItem(String name, Block block, UnaryOperator<Item.Properties> extra) {
		Registry.register(BuiltInRegistries.ITEM, Brewevolution.id(name),
				new BlockItem(block, extra.apply(itemSettings(name))));
	}

	private static Item.Properties itemSettings(String name) {
		return new Item.Properties()
				.useBlockDescriptionPrefix()
				.setId(ResourceKey.create(Registries.ITEM, Brewevolution.id(name)));
	}

	public static void registerBlocks() {
	}
}
