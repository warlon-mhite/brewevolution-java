package ch.brewevolution.fabric.client;

import ch.brewevolution.BrewevolutionClient;
import net.fabricmc.api.ClientModInitializer;

/** Fabric's client entry point. */
public final class BrewevolutionFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BrewevolutionClient.init();
	}
}
