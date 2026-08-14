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
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Brewevolution implements ModInitializer {
	public static final String MOD_ID = "brewevolution";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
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
	}
}
