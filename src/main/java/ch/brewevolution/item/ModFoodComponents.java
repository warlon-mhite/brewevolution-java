package ch.brewevolution.item;

import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.ItemConvertible;

/**
 * Nutrition carried over from the legacy workspace, with two corrections.
 *
 * <p>The old dried bread was configured with saturation modifiers of 3.0 and 3.5 — an order of
 * magnitude above anything in vanilla, which made a slice of stale bread a better meal than a
 * golden carrot. Those two are normalised here; every other value is the original's.
 *
 * <p>On 1.21.1 the empty vessel is returned by the food component itself
 * ({@code usingConvertsTo}); 1.21.2 moved that onto {@code Item.Settings.useRemainder}, and
 * per-drink consume times only became configurable with the consumable component in the same
 * release, so every drink here takes the default 1.6 seconds.
 */
public class ModFoodComponents {
	public static final FoodComponent CHEESE = new FoodComponent.Builder()
			.nutrition(2).saturationModifier(0.5f).build();
	public static final FoodComponent DRIED_BREAD = new FoodComponent.Builder()
			.nutrition(3).saturationModifier(0.6f).build();
	public static final FoodComponent DRIED_BREAD_SLICE = new FoodComponent.Builder()
			.nutrition(1).saturationModifier(0.3f).build();

	public static FoodComponent beer(ItemConvertible empty) {
		return drink(1, 0.2f, empty);
	}

	public static FoodComponent kvass(ItemConvertible empty) {
		return drink(1, 0.2f, empty);
	}

	public static FoodComponent mead(ItemConvertible empty) {
		return drink(1, 0.1f, empty);
	}

	public static FoodComponent cider(ItemConvertible empty) {
		return drink(4, 0.3f, empty);
	}

	public static FoodComponent calvados(ItemConvertible empty) {
		return drink(1, 0.1f, empty);
	}

	/**
	 * Rum, vodka, liqueur — {@code nutrition(4)}, the value the original shipped. It does blunt the
	 * empty-stomach rule (a shot on an empty stomach part-fills it, so the next one scales lower),
	 * but that is how the mod has always played and it is one number to change if you disagree.
	 */
	public static FoodComponent spirit(ItemConvertible empty) {
		return drink(4, 0.3f, empty);
	}

	/** Drinks are always drinkable — you do not need to be hungry to have one. */
	private static FoodComponent drink(int nutrition, float saturation, ItemConvertible empty) {
		return new FoodComponent.Builder()
				.nutrition(nutrition).saturationModifier(saturation)
				.alwaysEdible().usingConvertsTo(empty).build();
	}
}
