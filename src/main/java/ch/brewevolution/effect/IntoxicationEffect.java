package ch.brewevolution.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.world.ServerWorld;

/**
 * Being drunk. The penalties are re-applied in short bursts rather than granted in one long dose,
 * and the tier is recomputed from what is left in the blood on every burst — so a player sobers
 * down through hammered and drunk into tipsy, and stops suffering the moment they cross back.
 */
public class IntoxicationEffect extends StatusEffect {
	/** Refresh interval. Once every two seconds is plenty and keeps this off the hot path. */
	private static final int INTERVAL = 40;
	/** Slightly longer than the interval so the effects never visibly flicker. */
	private static final int PENALTY_DURATION = 60;

	public IntoxicationEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		StatusEffectInstance self = entity.getStatusEffect(ModEffects.INTOXICATION);
		int tier = self == null ? 0 : Intoxication.tierFor(self.getDuration());

		if (tier >= 1) {
			entity.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, PENALTY_DURATION, 0, true, false));
		}
		if (tier >= 2) {
			entity.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, PENALTY_DURATION, 0, true, false));
			entity.addStatusEffect(new StatusEffectInstance(StatusEffects.UNLUCK, PENALTY_DURATION, 0, true, false));
		}
		return true;
	}

	/** {@code duration} is what remains, which is exactly what decides the tier. */
	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return duration % INTERVAL == 0 && Intoxication.tierFor(duration) >= 1;
	}
}
