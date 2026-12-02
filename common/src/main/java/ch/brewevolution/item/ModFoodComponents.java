package ch.brewevolution.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.ItemLike;

/**
 * Nutrition carried over from the legacy workspace, with two corrections.
 *
 * <p>The old dried bread was configured with saturation modifiers of 3.0 and 3.5 — an order of
 * magnitude above anything in vanilla, which made a slice of stale bread a better meal than a
 * golden carrot. Those two are normalised here; every other value is the original's.
 *
 * <p>On 1.21.1 the empty vessel is returned by the food component itself
 * ({@code FoodProperties.Builder.usingConvertsTo}); 1.21.2 moved that onto {@code Item.Properties}, and
 * per-drink consume times only became configurable with the consumable component in the same
 * release, so every drink here takes the default 1.6 seconds.
 */
public class ModFoodComponents {
	public static final FoodProperties CHEESE = new FoodProperties.Builder()
			.nutrition(2).saturationModifier(0.5f).build();
	public static final FoodProperties DRIED_BREAD = new FoodProperties.Builder()
			.nutrition(3).saturationModifier(0.6f).build();
	public static final FoodProperties DRIED_BREAD_SLICE = new FoodProperties.Builder()
			.nutrition(1).saturationModifier(0.3f).build();

	public static FoodProperties beer(ItemLike empty) {
		return drink(1, 0.2f, empty);
	}

	public static FoodProperties kvass(ItemLike empty) {
		return drink(1, 0.2f, empty);
	}

	/**
	 * Mead hands back no fixed empty: the goat horn it returns is the one stored on the drink, given
	 * back by {@link MeadHornItem} after the last serving.
	 */
	public static final FoodProperties MEAD = drinkFood(1, 0.1f).build();

	public static FoodProperties cider(ItemLike empty) {
		return drink(4, 0.3f, empty);
	}

	public static FoodProperties calvados(ItemLike empty) {
		return drink(1, 0.1f, empty);
	}

	/**
	 * Rum, vodka, liqueur — {@code nutrition(4)}, the value the original shipped. It does blunt the
	 * empty-stomach rule (a shot on an empty stomach part-fills it, so the next one scales lower),
	 * but that is how the mod has always played and it is one number to change if you disagree.
	 */
	public static FoodProperties spirit(ItemLike empty) {
		return drink(4, 0.3f, empty);
	}

	/** Drinks are always drinkable — you do not need to be hungry to have one. */
	private static FoodProperties drink(int nutrition, float saturation, ItemLike empty) {
		return drinkFood(nutrition, saturation).usingConvertsTo(empty).build();
	}

	private static FoodProperties.Builder drinkFood(int nutrition, float saturation) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible();
	}
}
