
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package ch.brewevolution.init;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.gui.screens.MenuScreens;

import ch.brewevolution.client.gui.PressGUIScreen;
import ch.brewevolution.client.gui.BreewingGUIScreen;
import ch.brewevolution.client.gui.AlambicGUIScreen;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class BrewevolutionModScreens {
	@SubscribeEvent
	public static void clientLoad(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			MenuScreens.register(BrewevolutionModMenus.BREEWING_GUI, BreewingGUIScreen::new);
			MenuScreens.register(BrewevolutionModMenus.PRESS_GUI, PressGUIScreen::new);
			MenuScreens.register(BrewevolutionModMenus.ALAMBIC_GUI, AlambicGUIScreen::new);
		});
	}
}
