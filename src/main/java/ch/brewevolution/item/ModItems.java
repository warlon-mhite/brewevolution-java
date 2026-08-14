package ch.brewevolution.item;

import ch.brewevolution.Brewevolution;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

import java.util.function.Function;

public class ModItems {
	public static final Item HOPS = register("hops", Item::new);

	public static final Item CRUSHED_APPLE = register("crushed_apple", Item::new);
	/** Buckets do not stack, here or in vanilla. */
	public static final Item APPLE_JUICE_BUCKET = register("apple_juice_bucket",
			settings -> new Item(settings.maxCount(1)));
	public static final Item MOLASSES = register("molasses", Item::new);
	public static final Item EMPTY_BOTTLE = register("empty_bottle", Item::new);
	public static final Item HORN = register("horn", settings -> new Item(settings.maxCount(1)));

	public static final Item CHEESE = register("cheese",
			settings -> new Item(settings.food(ModFoodComponents.CHEESE)));
	public static final Item DRIED_BREAD = register("dried_bread",
			settings -> new Item(settings.food(ModFoodComponents.DRIED_BREAD)));
	public static final Item DRIED_BREAD_SLICE = register("dried_bread_slice",
			settings -> new Item(settings.food(ModFoodComponents.DRIED_BREAD_SLICE)));

	private static Item register(String name, Function<Item.Settings, Item> factory) {
		return Registry.register(Registries.ITEM, Brewevolution.id(name),
				factory.apply(new Item.Settings()
						.registryKey(RegistryKey.of(RegistryKeys.ITEM, Brewevolution.id(name)))));
	}

	public static void registerItems() {
	}
}
