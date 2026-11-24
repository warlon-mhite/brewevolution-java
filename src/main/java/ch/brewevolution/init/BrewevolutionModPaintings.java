
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package ch.brewevolution.init;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.world.entity.decoration.Motive;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class BrewevolutionModPaintings {
	@SubscribeEvent
	public static void registerMotives(RegistryEvent.Register<Motive> event) {
		event.getRegistry().register(new Motive(16, 16).setRegistryName("drunk_guy"));
		event.getRegistry().register(new Motive(16, 16).setRegistryName("brewevolution"));
		event.getRegistry().register(new Motive(32, 16).setRegistryName("drakkar"));
	}
}
