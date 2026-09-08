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

	/**
	 * How often drinking this burps, 0–1. Absent means never: the original burped on beer (35%) and
	 * cider (10%) and on nothing else, which a strength threshold could not express — kvass is as
	 * weak as beer is strong and burped in neither direction.
	 */
	public static final ComponentType<Float> BURP_CHANCE =
			register("burp_chance", builder -> builder.codec(Codec.FLOAT).packetCodec(PacketCodecs.FLOAT));

	private static <T> ComponentType<T> register(String name, UnaryOperator<ComponentType.Builder<T>> op) {
		return Registry.register(Registries.DATA_COMPONENT_TYPE, Brewevolution.id(name),
				op.apply(ComponentType.builder()).build());
	}

	public static void registerComponents() {
	}
}
