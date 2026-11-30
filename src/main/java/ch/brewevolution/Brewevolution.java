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
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Brewevolution implements ModInitializer {
	public static final String MOD_ID = "brewevolution";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Plant matter belongs in a composter; players expect it and other mods look for it. */
	private static void registerCompostables() {
		CompostingChanceRegistry.INSTANCE.add(ModItems.HOPS, 0.5f);
		CompostingChanceRegistry.INSTANCE.add(ModBlocks.HOPS_SEEDS, 0.3f);
		CompostingChanceRegistry.INSTANCE.add(ModItems.CRUSHED_APPLE, 0.5f);
		CompostingChanceRegistry.INSTANCE.add(ModItems.DRIED_BREAD, 0.85f);
		CompostingChanceRegistry.INSTANCE.add(ModItems.DRIED_BREAD_SLICE, 0.3f);
	}

	@Override
	public void onInitialize() {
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
