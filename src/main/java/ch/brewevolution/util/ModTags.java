package ch.brewevolution.util;

import ch.brewevolution.Brewevolution;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

/**
 * The mod's public tag surface. Everything another mod or a datapack needs in order to plug into
 * Brewevolution goes through one of these — no code dependency required.
 *
 * <p>The important one is {@link Items#ALCOHOLIC_DRINKS}: any item in that tag intoxicates the
 * player when consumed, using the strength carried by
 * {@link ch.brewevolution.component.ModComponents#ALCOHOL_STRENGTH} (or a default if absent).
 */
public class ModTags {
	public static class Blocks {
		/** The three brewing machines. Handy for other mods that care about "workstations". */
		public static final TagKey<Block> MACHINES = of("machines");

		private static TagKey<Block> of(String name) {
			return TagKey.of(RegistryKeys.BLOCK, Brewevolution.id(name));
		}
	}

	public static class Items {
		/** Consuming any item in this tag applies Intoxication. Add yours and it just works. */
		public static final TagKey<Item> ALCOHOLIC_DRINKS = of("alcoholic_drinks");
		/** Filled vessels — what the barrel and alambic hand back to the player. */
		public static final TagKey<Item> DRINKING_VESSELS = of("drinking_vessels");
		/** Empty vessels the machines accept as output containers. */
		public static final TagKey<Item> EMPTY_VESSELS = of("empty_vessels");
		/** Anything the alambic burns. Replaces the hardcoded blaze powder check. */
		public static final TagKey<Item> DISTILLERY_FUEL = of("distillery_fuel");
		/** Hops, ours and anyone else's. */
		public static final TagKey<Item> HOPS = of("hops");

		private static TagKey<Item> of(String name) {
			return TagKey.of(RegistryKeys.ITEM, Brewevolution.id(name));
		}
	}
}
