package ch.brewevolution.fabric;

import ch.brewevolution.platform.Events;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

public final class FabricEvents implements Events {
	@Override
	public void onLootTableLoad(LootTableListener listener) {
		LootTableEvents.MODIFY.register((key, builder, source, registries) ->
				listener.onLoad(key, source.isBuiltin(), registries, builder::withPool));
	}
}
