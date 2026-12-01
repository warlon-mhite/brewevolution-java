package ch.brewevolution.neoforge.data;

import ch.brewevolution.neoforge.NeoForgeRegistration;
import ch.brewevolution.platform.Services;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.concurrent.CompletableFuture;

/**
 * The data only NeoForge reads, written from what the mod registered: NeoForge keeps compost chances
 * in a data map, a datapack file, where Fabric takes the same numbers in code. Generated from the very
 * calls Fabric's registry takes ({@code Brewevolution.init}), so the two jars cannot disagree;
 * {@code ./gradlew :neoforge:runData} writes them to {@code neoforge/src/generated/resources}, which is
 * committed.
 */
public final class NeoForgeData {
	private NeoForgeData() {
	}

	public static void gather(GatherDataEvent.Client event) {
		NeoForgeRegistration registration = (NeoForgeRegistration) Services.REGISTRATION;
		event.createProvider((output, lookup) -> new DataMaps(output, lookup, registration));
	}

	private static final class DataMaps extends DataMapProvider {
		private final NeoForgeRegistration registration;

		DataMaps(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, NeoForgeRegistration registration) {
			super(output, lookup);
			this.registration = registration;
		}

		@Override
		protected void gather(HolderLookup.Provider provider) {
			// A farmer villager composts only vanilla's own short list, on either loader.
			var compostables = builder(NeoForgeDataMaps.COMPOSTABLES);
			registration.compostables().forEach((item, chance) ->
					compostables.add(item.asItem().builtInRegistryHolder(), new Compostable(chance, false), false));
		}
	}
}
