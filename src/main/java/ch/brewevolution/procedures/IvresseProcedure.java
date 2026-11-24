package ch.brewevolution.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber
public class IvresseProcedure {
	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			Entity entity = event.player;
			execute(event, entity);
		}
	}

	public static void execute(Entity entity) {
		execute(null, entity);
	}

	private static void execute(@Nullable Event event, Entity entity) {
		if (entity == null)
			return;
		if (entity.getPersistentData().getBoolean("Ivresse") == true) {
			entity.getPersistentData().putDouble("Ivresse", (entity.getPersistentData().getDouble("Ivresse") - 1));
			if (entity.getPersistentData().getDouble("Ivresse") == 0) {
				entity.getPersistentData().putBoolean("Ivresse", (false));
				entity.getPersistentData().putDouble("Ivresse", 1200);
				entity.getPersistentData().putDouble("howmanybeers", 0);
			}
		}
	}
}
