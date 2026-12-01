package ch.brewevolution.item;

import ch.brewevolution.Brewevolution;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public class ModItems {
	public static final Item HOPS = register("hops", new Item(new Item.Properties()));

	public static final Item CRUSHED_APPLE = register("crushed_apple", new Item(new Item.Properties()));
	/** Buckets do not stack, here or in vanilla. */
	public static final Item APPLE_JUICE_BUCKET = register("apple_juice_bucket",
			new Item(new Item.Properties().stacksTo(1)));
	public static final Item MOLASSES = register("molasses", new Item(new Item.Properties()));
	public static final Item EMPTY_BOTTLE = register("empty_bottle", new Item(new Item.Properties()));
	public static final Item HORN = register("horn", new Item(new Item.Properties()));

	public static final Item CHEESE = register("cheese",
			new Item(new Item.Properties().food(ModFoodComponents.CHEESE)));
	public static final Item DRIED_BREAD = register("dried_bread",
			new Item(new Item.Properties().food(ModFoodComponents.DRIED_BREAD)));
	public static final Item DRIED_BREAD_SLICE = register("dried_bread_slice",
			new Item(new Item.Properties().food(ModFoodComponents.DRIED_BREAD_SLICE)));

	/** 1.21.1 registers the instance directly; factory-style registration arrived in 1.21.3. */
	private static Item register(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, Brewevolution.id(name), item);
	}

	public static void registerItems() {
	}
}
