package ch.brewevolution.item;

import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.ConsumableComponents;
import net.minecraft.component.type.FoodComponent;

/**
 * Nutrition carried over from the legacy workspace, with two corrections.
 *
 * <p>The old dried bread was configured with saturation modifiers of 3.0 and 3.5 — an order of
 * magnitude above anything in vanilla, which made a slice of stale bread a better meal than a
 * golden carrot. Those two are normalised here; every other value is the original's.
 */
public class ModFoodComponents {
	public static final FoodComponent CHEESE = new FoodComponent.Builder()
			.nutrition(2).saturationModifier(0.5f).build();
	public static final FoodComponent DRIED_BREAD = new FoodComponent.Builder()
			.nutrition(3).saturationModifier(0.6f).build();
	public static final FoodComponent DRIED_BREAD_SLICE = new FoodComponent.Builder()
			.nutrition(1).saturationModifier(0.3f).build();

	public static final FoodComponent BEER = drinkFood(1, 0.2f);
	public static final FoodComponent KVASS = drinkFood(1, 0.2f);
	public static final FoodComponent MEAD = drinkFood(1, 0.1f);
	public static final FoodComponent CIDER = drinkFood(4, 0.3f);
	public static final FoodComponent CALVADOS = drinkFood(1, 0.1f);
	/**
	 * Rum, vodka, liqueur — {@code nutrition(4)}, the value the original shipped. It does blunt the
	 * empty-stomach rule (a shot on an empty stomach part-fills it, so the next one scales lower),
	 * but that is how the mod has always played and it is one number to change if you disagree.
	 */
	public static final FoodComponent SPIRIT = drinkFood(4, 0.3f);

	/** A long pull from a mug or a horn. */
	public static final ConsumableComponent SIP = drink(1.6f);
	/** Calvados, sipped rather than knocked back. */
	public static final ConsumableComponent NIP = drink(0.8f);
	/** A shot: rum, vodka, liqueur. */
	public static final ConsumableComponent SHOT = drink(0.4f);

	/** Drinks are always drinkable — you do not need to be hungry to have one. */
	private static FoodComponent drinkFood(int nutrition, float saturation) {
		return new FoodComponent.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible().build();
	}

	private static ConsumableComponent drink(float seconds) {
		return ConsumableComponents.drink().consumeSeconds(seconds).build();
	}
}
