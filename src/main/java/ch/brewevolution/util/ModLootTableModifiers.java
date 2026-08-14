package ch.brewevolution.util;

import ch.brewevolution.block.ModBlocks;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.Set;

/**
 * Hops seeds come out of grass, the way wheat seeds do.
 *
 * <p>This is the mod's only entry point: without it there is no way to obtain a hops seed, and
 * therefore no way to brew anything at all. The legacy version did it with a block-break event
 * handler that spawned the item directly; injecting into the vanilla loot table instead means it
 * respects Fortune-less silk-touch rules, the /loot command and any datapack that wants to change
 * the rate.
 */
public class ModLootTableModifiers {
	/** Matches the 10% the legacy break handler rolled. */
	private static final float SEED_CHANCE = 0.1f;

	private static final Set<RegistryKey<net.minecraft.loot.LootTable>> GRASS = Set.of(
			grass("short_grass"), grass("tall_grass"), grass("fern"), grass("large_fern"));

	private static RegistryKey<net.minecraft.loot.LootTable> grass(String name) {
		return RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.ofVanilla("blocks/" + name));
	}

	public static void register() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (source.isBuiltin() && GRASS.contains(key)) {
				tableBuilder.pool(LootPool.builder()
						.rolls(ConstantLootNumberProvider.create(1f))
						.conditionally(RandomChanceLootCondition.builder(SEED_CHANCE))
						.with(ItemEntry.builder(ModBlocks.HOPS_SEEDS))
						.build());
			}
		});
	}
}
