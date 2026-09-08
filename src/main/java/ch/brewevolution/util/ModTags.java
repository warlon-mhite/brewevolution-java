package ch.brewevolution.util;

import ch.brewevolution.Brewevolution;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

/**
 * The tags this mod's code reads. Everything another mod or a datapack needs in order to plug into
 * Brewevolution goes through one of these — no code dependency required.
 *
 * <p>The important one is {@link Items#ALCOHOLIC_DRINKS}: any item in that tag intoxicates the
 * player when consumed, using the strength carried by
 * {@link ch.brewevolution.component.ModComponents#ALCOHOL_STRENGTH} (or a default if absent).
 *
 * <p>Tags that only exist as data — {@code #brewevolution:hops}, used by the beer recipe, and
 * {@code #brewevolution:machines}, which labels the three workstations for other mods — have no
 * constant here on purpose: a {@code TagKey} nothing calls is a tag nothing enforces.
 */
public class ModTags {
	public static class Items {
		/** Consuming any item in this tag applies Intoxication. Add yours and it just works. */
		public static final TagKey<Item> ALCOHOLIC_DRINKS = of("alcoholic_drinks");
		/** Anything the alambic burns. Replaces the hardcoded blaze powder check. */
		public static final TagKey<Item> DISTILLERY_FUEL = of("distillery_fuel");
		/**
		 * What the machines accept in their liquid slot. A recipe naming a {@code liquid} the tag
		 * does not list still works when a player loads it by hand, but automation will not route
		 * it — so a new beverage adds its liquid here as well as to its recipe.
		 */
		public static final TagKey<Item> MACHINE_LIQUIDS = of("machine_liquids");

		private static TagKey<Item> of(String name) {
			return TagKey.of(RegistryKeys.ITEM, Brewevolution.id(name));
		}
	}
}
