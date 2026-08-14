package ch.brewevolution.sound;

import ch.brewevolution.Brewevolution;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
	public static final SoundEvent BURP = register("burp");
	public static final SoundEvent PRESSING = register("pressing");

	private static SoundEvent register(String name) {
		Identifier id = Brewevolution.id(name);
		return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
	}

	public static void registerSounds() {
	}
}
