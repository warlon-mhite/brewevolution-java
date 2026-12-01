package ch.brewevolution.neoforge.client;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.platform.client.ClientServices;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/** NeoForge's client entry point; a dedicated server never loads it. */
@Mod(value = Brewevolution.MOD_ID, dist = Dist.CLIENT)
public final class BrewevolutionNeoForgeClient {
	public BrewevolutionNeoForgeClient(IEventBus modBus) {
		((NeoForgeClientRegistration) ClientServices.CLIENT).listen(modBus);
	}
}
