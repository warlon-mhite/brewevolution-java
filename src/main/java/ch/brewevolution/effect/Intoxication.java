package ch.brewevolution.effect;

import ch.brewevolution.component.ModComponents;
import ch.brewevolution.sound.ModSounds;
import ch.brewevolution.util.ModTags;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.World;

/**
 * The drunkenness rule, in one place.
 *
 * <p>The legacy mod tracked an {@code alcoholinblood} double on player NBT that was only ever
 * incremented — a player who crossed the threshold stayed drunk for the life of the save — and
 * stored its timer under a key it also wrote as a boolean. Both are gone: intoxication is a real
 * status effect, so vanilla owns the syncing, the persistence, the decay and the milk-bucket cure.
 *
 * <p>What survives from the original design is the rule that made it interesting: drinking on an
 * empty stomach hits harder. In the legacy code the steepest tier sat behind an unreachable
 * {@code else if}, so it never once fired. Here it does.
 */
public final class Intoxication {
	/** Strength applied to a tagged drink that carries no explicit strength component. */
	public static final int DEFAULT_STRENGTH = 15;

	/** One alcohol point buys this much intoxication. Beer at 15 => 30s on a full stomach. */
	private static final int TICKS_PER_POINT = 40;
	/** Hard ceiling. Without it, a stack of liqueur is an afternoon of blindness. */
	private static final int MAX_DURATION = 6000;

	/**
	 * Below this you are merely tipsy; the effect shows but costs you nothing. Four beers on a full
	 * stomach, which is where the original put the line: it needed 60 alcohol points before any
	 * penalty, and beer was worth 15.
	 */
	private static final int DRUNK_THRESHOLD = 2400;
	/** Above this you are properly hammered — six beers. */
	private static final int HAMMERED_THRESHOLD = 3600;

	private Intoxication() {
	}

	/**
	 * Applies the drink in {@code stack} to {@code entity}. Safe to call from other mods; it is a
	 * no-op on the client and for anything that is not a player.
	 */
	public static void drink(World world, LivingEntity entity, ItemStack stack) {
		if (world.isClient() || !(entity instanceof PlayerEntity player)) {
			return;
		}
		int strength = stack.getOrDefault(ModComponents.ALCOHOL_STRENGTH, DEFAULT_STRENGTH);
		apply(player, strength);

		float burpChance = stack.getOrDefault(ModComponents.BURP_CHANCE, 0f);
		if (burpChance > 0f && world.getRandom().nextFloat() < burpChance) {
			world.playSound(null, player.getBlockPos(), ModSounds.BURP, SoundCategory.PLAYERS, 1f, 1f);
		}
	}

	/**
	 * Applies {@code strength} alcohol points, scaled by how full the player is.
	 *
	 * <p>The instance is always amplifier 0. How drunk you are is a function of what is left in the
	 * blood, and {@link IntoxicationEffect} reads it back from the remaining duration every two
	 * seconds — baking a tier in at the moment of drinking would hold a player at full nausea and
	 * mining fatigue for the whole five minutes and then drop them sober off a cliff, which is not
	 * what sobering up looks like.
	 */
	public static void apply(PlayerEntity player, int strength) {
		int scaled = scaleForHunger(strength, player.getHungerManager().getFoodLevel());
		int added = scaled * TICKS_PER_POINT;

		StatusEffectInstance current = player.getStatusEffect(ModEffects.INTOXICATION);
		int duration = Math.min(MAX_DURATION, (current == null ? 0 : current.getDuration()) + added);

		player.addStatusEffect(new StatusEffectInstance(ModEffects.INTOXICATION, duration, 0, false, true, true));
	}

	/**
	 * The empty-stomach penalty. The legacy values were 15 / 25 / 30 for beer at food levels
	 * &gt;10, &le;10 and &le;3 — ratios of roughly 1, 1.6 and 2.
	 */
	public static int scaleForHunger(int strength, int foodLevel) {
		if (foodLevel > 10) {
			return strength;
		}
		if (foodLevel > 3) {
			return Math.round(strength * 1.6f);
		}
		return strength * 2;
	}

	/** Tipsy (0), drunk (1), hammered (2), by how much is still in the blood. */
	public static int tierFor(int duration) {
		if (duration < DRUNK_THRESHOLD) {
			return 0;
		}
		return duration < HAMMERED_THRESHOLD ? 1 : 2;
	}

	/** True if {@code stack} is something this mod considers a drink. */
	public static boolean isAlcoholic(ItemStack stack) {
		return stack.isIn(ModTags.Items.ALCOHOLIC_DRINKS);
	}
}
