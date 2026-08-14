package ch.brewevolution.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.world.ServerWorld;

/**
 * Being drunk. The penalties are re-applied in short bursts rather than granted in one long dose,
 * so they fade as the intoxication itself decays — and so a player who sobers up stops suffering
 * immediately instead of sitting out a three-minute unluck timer.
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
		if (amplifier >= 1) {
			entity.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, PENALTY_DURATION, 0, true, false));
		}
		if (amplifier >= 2) {
			entity.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, PENALTY_DURATION, 0, true, false));
			entity.addStatusEffect(new StatusEffectInstance(StatusEffects.UNLUCK, PENALTY_DURATION, 0, true, false));
		}
		return true;
	}

	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return amplifier >= 1 && duration % INTERVAL == 0;
	}
}
