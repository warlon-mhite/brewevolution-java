package ch.brewevolution.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * Being drunk. The penalties are re-applied in short bursts rather than granted in one long dose,
 * and the tier is recomputed from what is left in the blood on every burst — so a player sobers
 * down through hammered and drunk into tipsy, and stops suffering the moment they cross back.
 */
public class IntoxicationEffect extends MobEffect {
	/** Refresh interval. Once every two seconds is plenty and keeps this off the hot path. */
	private static final int INTERVAL = 40;
	/** Slightly longer than the interval so the effects never visibly flicker. */
	private static final int PENALTY_DURATION = 60;

	public IntoxicationEffect(MobEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public boolean applyEffectTick(ServerLevel world, LivingEntity entity, int amplifier) {
		MobEffectInstance self = entity.getEffect(ModEffects.INTOXICATION);
		int tier = self == null ? 0 : Intoxication.tierFor(self.getDuration());

		if (tier >= 1) {
			entity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, PENALTY_DURATION, 0, true, false));
		}
		if (tier >= 2) {
			entity.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, PENALTY_DURATION, 0, true, false));
			entity.addEffect(new MobEffectInstance(MobEffects.UNLUCK, PENALTY_DURATION, 0, true, false));
		}
		return true;
	}

	/** {@code duration} is what remains, which is exactly what decides the tier. */
	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return duration % INTERVAL == 0 && Intoxication.tierFor(duration) >= 1;
	}
}
