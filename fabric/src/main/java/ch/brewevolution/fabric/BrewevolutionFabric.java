package ch.brewevolution.fabric;

import ch.brewevolution.Brewevolution;
import net.fabricmc.api.ModInitializer;

/** Fabric's entry point: Fabric takes every registration here, in any order. */
public final class BrewevolutionFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		Brewevolution.init();
	}
}
