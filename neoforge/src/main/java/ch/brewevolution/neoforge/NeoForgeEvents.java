package ch.brewevolution.neoforge;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.platform.Events;
import ch.brewevolution.util.LootTableOrigin;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;

public final class NeoForgeEvents implements Events {
	@Override
	public void onLootTableLoad(LootTableListener listener) {
		NeoForge.EVENT_BUS.addListener(LootTableLoadEvent.class, event -> listener.onLoad(
				event.getKey(), LootTableOrigin.fromTheGameOrAMod(event.getName()), event.getRegistries(),
				new Editor(event.getTable())));
	}

	/** NeoForge hands over a table already built; a pool added to it needs a name of its own. */
	private static final class Editor implements LootTableEditor {
		private final LootTable table;
		private int added;

		Editor(LootTable table) {
			this.table = table;
		}

		@Override
		public void addPool(LootPool.Builder pool) {
			table.addPool(pool.name(Brewevolution.MOD_ID + ":added_" + added++).build());
		}
	}
}
