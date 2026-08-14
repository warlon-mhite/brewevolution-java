package ch.brewevolution.effect;

import ch.brewevolution.Brewevolution;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

public class ModEffects {
	public static final RegistryEntry<StatusEffect> INTOXICATION = register("intoxication",
			new IntoxicationEffect(StatusEffectCategory.HARMFUL, 0xC8A02A));

	private static RegistryEntry<StatusEffect> register(String name, StatusEffect effect) {
		return Registry.registerReference(Registries.STATUS_EFFECT, Brewevolution.id(name), effect);
	}

	public static void registerEffects() {
	}
}
