package ch.brewevolution.screen;

import ch.brewevolution.Brewevolution;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.math.BlockPos;

public class ModScreenHandlers {
	public static final ScreenHandlerType<MachineScreenHandler> MACHINE = Registry.register(
			Registries.SCREEN_HANDLER, Brewevolution.id("machine"),
			new ExtendedScreenHandlerType<>(MachineScreenHandler::new, BlockPos.PACKET_CODEC));

	public static void registerScreenHandlers() {
	}
}
