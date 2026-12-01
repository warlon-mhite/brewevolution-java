package ch.brewevolution.platform;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;

/** The game's moments the mod listens to. Each method adds a listener; call them while the mod starts. */
public interface Events {

	/** For every loot table as it loads, at start and on every {@code /reload}. */
	void onLootTableLoad(LootTableListener listener);

	@FunctionalInterface
	interface LootTableListener {
		/**
		 * @param builtIn whether the table is the game's own (or a mod's), as opposed to one a
		 *                datapack put in its place — a datapack's table is left as its author wrote it
		 */
		void onLoad(ResourceKey<LootTable> key, boolean builtIn, HolderLookup.Provider registries, LootTableEditor table);
	}

	/** What the mod does to a table it did not write. */
	interface LootTableEditor {

		/** Adds a pool of its own, rolled after the table's own. */
		void addPool(LootPool.Builder pool);
	}
}
