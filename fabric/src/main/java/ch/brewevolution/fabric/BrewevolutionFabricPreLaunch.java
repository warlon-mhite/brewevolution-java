package ch.brewevolution.fabric;

import ch.brewevolution.cheers.EmotecraftEmote;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/**
 * Fabric's earliest entry point, before any mod's initializer: the cheers emote goes into
 * Emotecraft's folder before Emotecraft reads it (in its client initializer), so it shows in the
 * very first game. Touches no Minecraft class.
 */
public final class BrewevolutionFabricPreLaunch implements PreLaunchEntrypoint {
	@Override
	public void onPreLaunch() {
		FabricLoader loader = FabricLoader.getInstance();
		if (loader.getEnvironmentType() == EnvType.CLIENT && loader.isModLoaded("emotecraft")) {
			EmotecraftEmote.install(loader.getGameDir(), loader.getConfigDir());
		}
	}
}
