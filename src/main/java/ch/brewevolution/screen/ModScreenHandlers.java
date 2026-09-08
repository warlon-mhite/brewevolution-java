package ch.brewevolution.screen;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.recipe.MachineType;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;

public class ModScreenHandlers {
	/**
	 * The screen-opening payload is the machine type, not its position: it is what decides the slot
	 * layout and the background, and it means the client never has to look the block entity up.
	 */
	public static final ScreenHandlerType<MachineScreenHandler> MACHINE = Registry.register(
			Registries.SCREEN_HANDLER, Brewevolution.id("machine"),
			new ExtendedScreenHandlerType<>(MachineScreenHandler::new, MachineType.PACKET_CODEC));

	public static void registerScreenHandlers() {
	}
}
