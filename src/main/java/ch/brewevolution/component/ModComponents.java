package ch.brewevolution.component;

import ch.brewevolution.Brewevolution;
import com.mojang.serialization.Codec;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.function.UnaryOperator;

public class ModComponents {
	/**
	 * How hard a drink hits, in alcohol points. Read by the intoxication hook for any item in
	 * {@link ch.brewevolution.util.ModTags.Items#ALCOHOLIC_DRINKS}; items in the tag without the
	 * component fall back to {@link ch.brewevolution.effect.Intoxication#DEFAULT_STRENGTH}.
	 */
	public static final ComponentType<Integer> ALCOHOL_STRENGTH =
			register("alcohol_strength", builder -> builder.codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT));

	private static <T> ComponentType<T> register(String name, UnaryOperator<ComponentType.Builder<T>> op) {
		return Registry.register(Registries.DATA_COMPONENT_TYPE, Brewevolution.id(name),
				op.apply(ComponentType.builder()).build());
	}

	public static void registerComponents() {
	}
}
