package ch.brewevolution.effect;

import ch.brewevolution.Brewevolution;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class ModEffects {
	public static final Holder<MobEffect> INTOXICATION = register("intoxication",
			new IntoxicationEffect(MobEffectCategory.HARMFUL, 0xC8A02A));

	private static Holder<MobEffect> register(String name, MobEffect effect) {
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Brewevolution.id(name), effect);
	}

	public static void registerEffects() {
	}
}
