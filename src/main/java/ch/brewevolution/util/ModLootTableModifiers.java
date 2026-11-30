package ch.brewevolution.util;

import ch.brewevolution.block.ModBlocks;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import java.util.Set;

/**
 * Hops seeds come out of grass, the way wheat seeds do.
 *
 * <p>This is the mod's only entry point: without it there is no way to obtain a hops seed, and
 * therefore no way to brew anything at all. The legacy version did it with a block-break event
 * handler that spawned the item directly; injecting into the vanilla loot table instead means it
 * respects the /loot command and any datapack that wants to change the rate.
 *
 * <p>The two conditions matter for parity with wheat seeds: shears give you the grass itself and
 * no seeds, and seeds burn in an explosion like every other vanilla grass drop.
 *
 * <p>Grass and tall grass only — ferns drop wheat seeds in vanilla but never dropped hops here.
 */
public class ModLootTableModifiers {
	/** Matches the 10% the legacy break handler rolled. */
	private static final float SEED_CHANCE = 0.1f;

	private static final Set<ResourceKey<LootTable>> GRASS = Set.of(
			grass("short_grass"), grass("tall_grass"));

	private static ResourceKey<LootTable> grass(String name) {
		return ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("blocks/" + name));
	}

	public static void register() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!source.isBuiltin() || !GRASS.contains(key)) {
				return;
			}
			tableBuilder.pool(LootPool.lootPool()
					.setRolls(ConstantValue.exactly(1f))
					.when(InvertedLootItemCondition.invert(MatchTool.toolMatches(
							ItemPredicate.Builder.item()
									.of(registries.lookupOrThrow(Registries.ITEM), Items.SHEARS))))
					.when(LootItemRandomChanceCondition.randomChance(SEED_CHANCE))
					.add(LootItem.lootTableItem(ModBlocks.HOPS_SEEDS))
					.apply(ApplyExplosionDecay.explosionDecay())
					.build());
		});
	}
}
