package ch.brewevolution;

import ch.brewevolution.block.ModBlocks;
import ch.brewevolution.cheers.Cheers;
import ch.brewevolution.block.entity.ModBlockEntities;
import ch.brewevolution.component.ModComponents;
import ch.brewevolution.effect.ModEffects;
import ch.brewevolution.item.ModItemGroups;
import ch.brewevolution.item.ModItems;
import ch.brewevolution.recipe.ModRecipes;
import ch.brewevolution.screen.ModScreenHandlers;
import ch.brewevolution.sound.ModSounds;
import ch.brewevolution.util.ModLootTableModifiers;
import ch.brewevolution.platform.Services;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The mod, on any loader. Each loader's entry point calls {@link #init()} once, while the game's
 * registries are open; everything the mod adds is registered from here.
 */
public final class Brewevolution {
	public static final String MOD_ID = "brewevolution";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Plant matter belongs in a composter; players expect it and other mods look for it. */
	private static void registerCompostables() {
		Services.REGISTRATION.compostable(ModItems.HOPS, 0.5f);
		Services.REGISTRATION.compostable(ModBlocks.HOPS_SEEDS, 0.3f);
		Services.REGISTRATION.compostable(ModItems.CRUSHED_APPLE, 0.5f);
		Services.REGISTRATION.compostable(ModItems.DRIED_BREAD, 0.85f);
		Services.REGISTRATION.compostable(ModItems.DRIED_BREAD_SLICE, 0.3f);
	}

	/**
	 * The alambic's copper ages, scrapes and waxes as vanilla's: each stage oxidises into the next,
	 * and honeycomb fixes any stage in its waxed twin.
	 */
	private static void registerWeathering() {
		Services.REGISTRATION.weathersInto(ModBlocks.ALAMBIC, ModBlocks.EXPOSED_ALAMBIC);
		Services.REGISTRATION.weathersInto(ModBlocks.EXPOSED_ALAMBIC, ModBlocks.WEATHERED_ALAMBIC);
		Services.REGISTRATION.weathersInto(ModBlocks.WEATHERED_ALAMBIC, ModBlocks.OXIDIZED_ALAMBIC);
		Services.REGISTRATION.waxesInto(ModBlocks.ALAMBIC, ModBlocks.WAXED_ALAMBIC);
		Services.REGISTRATION.waxesInto(ModBlocks.EXPOSED_ALAMBIC, ModBlocks.WAXED_EXPOSED_ALAMBIC);
		Services.REGISTRATION.waxesInto(ModBlocks.WEATHERED_ALAMBIC, ModBlocks.WAXED_WEATHERED_ALAMBIC);
		Services.REGISTRATION.waxesInto(ModBlocks.OXIDIZED_ALAMBIC, ModBlocks.WAXED_OXIDIZED_ALAMBIC);
	}

	private Brewevolution() {
	}

	public static void init() {
		// Order matters: components before the items that carry them, items before the blocks
		// whose filled vessels hand them back, everything before the creative tab that lists it.
		ModComponents.registerComponents();
		ModItems.registerItems();
		ModBlocks.registerBlocks();
		ModBlockEntities.registerBlockEntities();
		ModScreenHandlers.registerScreenHandlers();
		ModRecipes.registerRecipes();
		ModItemGroups.registerItemGroups();
		ModEffects.registerEffects();
		ModSounds.registerSounds();
		ModLootTableModifiers.register();
		registerCompostables();
		registerWeathering();
		Cheers.registerPayloads();
	}
}
