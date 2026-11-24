
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package ch.brewevolution.init;

import net.minecraftforge.fmllegacy.network.IContainerFactory;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.List;
import java.util.ArrayList;

import ch.brewevolution.world.inventory.PressGUIMenu;
import ch.brewevolution.world.inventory.BreewingGUIMenu;
import ch.brewevolution.world.inventory.AlambicGUIMenu;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class BrewevolutionModMenus {
	private static final List<MenuType<?>> REGISTRY = new ArrayList<>();
	public static final MenuType<BreewingGUIMenu> BREEWING_GUI = register("breewing_gui",
			(id, inv, extraData) -> new BreewingGUIMenu(id, inv, extraData));
	public static final MenuType<PressGUIMenu> PRESS_GUI = register("press_gui", (id, inv, extraData) -> new PressGUIMenu(id, inv, extraData));
	public static final MenuType<AlambicGUIMenu> ALAMBIC_GUI = register("alambic_gui",
			(id, inv, extraData) -> new AlambicGUIMenu(id, inv, extraData));

	private static <T extends AbstractContainerMenu> MenuType<T> register(String registryname, IContainerFactory<T> containerFactory) {
		MenuType<T> menuType = new MenuType<T>(containerFactory);
		menuType.setRegistryName(registryname);
		REGISTRY.add(menuType);
		return menuType;
	}

	@SubscribeEvent
	public static void registerContainers(RegistryEvent.Register<MenuType<?>> event) {
		event.getRegistry().registerAll(REGISTRY.toArray(new MenuType[0]));
	}
}
