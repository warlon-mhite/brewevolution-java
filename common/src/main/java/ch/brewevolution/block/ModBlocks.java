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
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

/**
 * 1.21.1 registers block and item instances directly — the factory style that lets a block know its
 * own registry key before construction arrived in 1.21.3.
 */
public class ModBlocks {
	/** Spirits and mead do not burp; only beer and cider ever did. */
	private static final float NO_BURP = 0f;

	/** Servings in a full bottle, spent one at a time by pouring into a glass. */
	public static final int BOTTLE_SERVINGS = 4;

	// --- empty vessels, registered first so the filled ones can hand them back on use ---
	public static final Block MUG = registerVessel("mug");
	public static final Block GLASS = registerVessel("glass");

	// --- filled vessels: drinking one returns the empty and applies intoxication ---
	public static final Block BEER_MUG = registerDrink("beer_mug", ModFoodComponents.beer(MUG), 15, 0.35f);
	public static final Block KVASS_MUG = registerDrink("kvass_mug", ModFoodComponents.kvass(MUG), 5, NO_BURP);
	public static final Block CIDER_GLASS = registerDrink("cider_glass", ModFoodComponents.cider(GLASS), 15, 0.10f);
	public static final Block CALVADOS_GLASS = registerDrink("calvados_glass", ModFoodComponents.calvados(GLASS), 20,
			NO_BURP);
	public static final Block RUM_GLASS = registerDrink("rum_glass", ModFoodComponents.spirit(GLASS), 20, NO_BURP);
	public static final Block VODKA_GLASS = registerDrink("vodka_glass", ModFoodComponents.spirit(GLASS), 25, NO_BURP);
	public static final Block LIQUEUR_GLASS = registerDrink("liqueur_glass", ModFoodComponents.spirit(GLASS), 28,
			NO_BURP);

	// --- bottles: poured into glasses rather than drunk from, four servings each ---
	public static final Block CIDER_BOTTLE = registerBottle("cider_bottle", () -> CIDER_GLASS);
	public static final Block CALVADOS_BOTTLE = registerBottle("calvados_bottle", () -> CALVADOS_GLASS);
	public static final Block RUM_BOTTLE = registerBottle("rum_bottle", () -> RUM_GLASS);
	public static final Block VODKA_BOTTLE = registerBottle("vodka_bottle", () -> VODKA_GLASS);
	public static final Block LIQUEUR_BOTTLE = registerBottle("liqueur_bottle", () -> LIQUEUR_GLASS);

	public static final Block MEAD_HORN = registerDrink("mead_horn", ModFoodComponents.mead(ModItems.HORN), 18,
			NO_BURP);

	// --- crop: eight states of one block, not eight blocks ---
	public static final Block HOPS_CROP = registerWithoutItem("hops_crop",
			new HopsCropBlock(BlockBehaviour.Properties.of().noCollission().randomTicks().instabreak()
					.sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)));

	/**
	 * The seed item lives here rather than in {@link ModItems} on purpose: the filled vessels need
	 * {@code ModItems.HORN} while they are being registered, so the dependency between the two
	 * classes has to point one way only or static initialisation deadlocks on a half-built class.
	 */
	public static final Item HOPS_SEEDS = Registry.register(BuiltInRegistries.ITEM, Brewevolution.id("hops_seeds"),
			new BlockItem(HOPS_CROP, new Item.Properties()));

	// --- machines ---
	public static final Block BEER_BARREL = register("beer_barrel",
			new BeerBarrelBlock(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion()
					.sound(SoundType.WOOD)));
	public static final Block ALAMBIC = register("alambic",
			new AlambicBlock(BlockBehaviour.Properties.of().strength(3.5f).requiresCorrectToolForDrops().noOcclusion()
					.sound(SoundType.METAL)));
	public static final Block PRESS = register("press",
			new PressBlock(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion()
					.sound(SoundType.WOOD)));

	// --- furniture ---
	public static final Block APERO_BOARD = register("apero_board",
			new AperoBoardBlock(BlockBehaviour.Properties.of().strength(0.5f).noOcclusion()
					.sound(SoundType.WOOD)));
	public static final Block BEER_SIGN = register("beer_sign",
			new BeerSignBlock(BlockBehaviour.Properties.of().strength(1f).noOcclusion()
					.sound(SoundType.WOOD)));

	// ------------------------------------------------------------------------------------------

	private static BlockBehaviour.Properties vesselSettings() {
		return BlockBehaviour.Properties.of().strength(0.3f).noOcclusion().sound(SoundType.GLASS);
	}

	private static Block registerVessel(String name) {
		return register(name, new VesselBlock(vesselSettings()));
	}

	/**
	 * A full bottle: four servings, poured one at a time into a placed glass. The servings ride on
	 * durability, which shows the level in the slot and keeps bottles unstackable — a stack sharing
	 * one counter is how the original quietly destroyed 63 bottles at a time.
	 */
	private static Block registerBottle(String name, Supplier<Block> filledGlass) {
		Block block = new BottleBlock(vesselSettings(), filledGlass);
		Item.Properties itemSettings = new Item.Properties().durability(BOTTLE_SERVINGS);
		Registry.register(BuiltInRegistries.ITEM, Brewevolution.id(name), new BottleItem(block, itemSettings));
		return Registry.register(BuiltInRegistries.BLOCK, Brewevolution.id(name), block);
	}

	/**
	 * A filled vessel. The block is placeable furniture; its item is drinkable and converts back
	 * into the empty when finished, which on 1.21.1 is carried by the food component itself.
	 */
	private static Block registerDrink(String name, FoodProperties food, int alcoholStrength, float burpChance) {
		Block block = new VesselBlock(vesselSettings());
		Item.Properties itemSettings = new Item.Properties()
				.food(food)
				.component(ModComponents.BURP_CHANCE, burpChance)
				.component(ModComponents.ALCOHOL_STRENGTH, alcoholStrength)
				// Stackable, because a barrel serves a round rather than a single mug. The original
				// made every drink unstackable; that is the one place the port's batch output is
				// worth the divergence, and the cost per drink is unchanged.
				.stacksTo(16);
		Registry.register(BuiltInRegistries.ITEM, Brewevolution.id(name), new DrinkableBlockItem(block, itemSettings));
		return Registry.register(BuiltInRegistries.BLOCK, Brewevolution.id(name), block);
	}

	private static Block register(String name, Block block) {
		registerBlockItem(name, block, UnaryOperator.identity());
		return Registry.register(BuiltInRegistries.BLOCK, Brewevolution.id(name), block);
	}

	private static Block registerWithoutItem(String name, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK, Brewevolution.id(name), block);
	}

	private static void registerBlockItem(String name, Block block, UnaryOperator<Item.Properties> extra) {
		Registry.register(BuiltInRegistries.ITEM, Brewevolution.id(name),
				new BlockItem(block, extra.apply(new Item.Properties())));
	}

	public static void registerBlocks() {
	}
}
