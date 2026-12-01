package ch.brewevolution.sound;

import ch.brewevolution.Brewevolution;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class ModSounds {
	public static final SoundEvent BURP = register("burp");
	public static final SoundEvent PRESSING = register("pressing");

	private static SoundEvent register(String name) {
		ResourceLocation id = Brewevolution.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void registerSounds() {
	}
}
