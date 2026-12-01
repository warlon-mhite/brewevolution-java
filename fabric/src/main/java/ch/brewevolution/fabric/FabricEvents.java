package ch.brewevolution.fabric;

import ch.brewevolution.platform.Events;
import ch.brewevolution.util.LootTableOrigin;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public final class FabricEvents implements Events {
	@Override
	public void onLootTableLoad(LootTableListener listener) {
		LootTableEvents.MODIFY.register((key, builder, source, registries) ->
				listener.onLoad(key, fromTheGameOrAMod(key, source), registries, builder::withPool));
	}

	/**
	 * Fabric's own answer, with one gap filled: it files every pack but vanilla's main one and the mods'
	 * as a datapack, Mojang's experiment packs among them, so a table it calls a datapack's is asked the
	 * rule both loaders share ({@link LootTableOrigin}). Another mod's replacement made in code is left as
	 * that mod made it, as a datapack's is.
	 */
	private static boolean fromTheGameOrAMod(ResourceKey<LootTable> key, LootTableSource source) {
		return switch (source) {
			case VANILLA, MOD -> true;
			case REPLACED -> false;
			case DATA_PACK -> LootTableOrigin.fromTheGameOrAMod(key.identifier());
		};
	}
}
