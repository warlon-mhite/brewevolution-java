package ch.brewevolution.component;

import ch.brewevolution.Brewevolution;
import com.mojang.serialization.Codec;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;

public class ModComponents {
	/**
	 * How hard a drink hits, in alcohol points. Read by the intoxication hook for any item in
	 * {@link ch.brewevolution.util.ModTags.Items#ALCOHOLIC_DRINKS}; items in the tag without the
	 * component fall back to {@link ch.brewevolution.effect.Intoxication#DEFAULT_STRENGTH}.
	 */
	public static final DataComponentType<Integer> ALCOHOL_STRENGTH =
			register("alcohol_strength", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

	/**
	 * How often drinking this burps, 0–1. Absent means never: the original burped on beer (35%) and
	 * cider (10%) and on nothing else, which a strength threshold could not express — kvass is as
	 * weak as beer is strong and burped in neither direction.
	 */
	public static final DataComponentType<Float> BURP_CHANCE =
			register("burp_chance", builder -> builder.persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT));

	/**
	 * The item this drink is served in, handed back when the last serving is drunk. A machine stores
	 * it when a recipe marks one of its inputs {@code "vessel": true}: the goat horn mead is brewed
	 * in comes back as the same horn.
	 */
	public static final DataComponentType<Vessel> VESSEL =
			register("vessel", builder -> builder.persistent(Vessel.CODEC).networkSynchronized(Vessel.STREAM_CODEC));

	/**
	 * Servings left in a drink that holds more than one. Not durability: two damaged items of one
	 * kind can be merged at a crafting table or a grindstone into a fresh one, which would throw
	 * away the vessel each of them was keeping.
	 */
	public static final DataComponentType<Integer> SERVINGS =
			register("servings", builder -> builder.persistent(ExtraCodecs.POSITIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

	private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> op) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Brewevolution.id(name),
				op.apply(DataComponentType.builder()).build());
	}

	public static void registerComponents() {
	}
}
