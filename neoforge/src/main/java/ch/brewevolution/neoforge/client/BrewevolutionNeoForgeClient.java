package ch.brewevolution.neoforge.client;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.cheers.EmotecraftEmote;
import ch.brewevolution.platform.client.ClientServices;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/** NeoForge's client entry point; a dedicated server never loads it. */
@Mod(value = Brewevolution.MOD_ID, dist = Dist.CLIENT)
public final class BrewevolutionNeoForgeClient {
	public BrewevolutionNeoForgeClient(IEventBus modBus) {
		((NeoForgeClientRegistration) ClientServices.CLIENT).listen(modBus);
		// Emotecraft reads its emotes folder in its own constructor, which the manifest orders after
		// this one, so the cheers emote is there for the very first game.
		if (ModList.get().isLoaded("emotecraft")) {
			EmotecraftEmote.install(FMLPaths.GAMEDIR.get(), FMLPaths.CONFIGDIR.get());
		}
	}
}
