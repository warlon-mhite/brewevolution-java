package ch.brewevolution;

import ch.brewevolution.block.ModBlocks;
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
	}
}
