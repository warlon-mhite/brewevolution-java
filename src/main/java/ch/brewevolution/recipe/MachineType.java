package ch.brewevolution.recipe;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.StringIdentifiable;

/** Which machine a fermenting recipe belongs to. Written as {@code "machine": "alambic"} in JSON. */
public enum MachineType implements StringIdentifiable {
	BEER_BARREL("beer_barrel"),
	ALAMBIC("alambic"),
	PRESS("press");

	public static final Codec<MachineType> CODEC = StringIdentifiable.createCodec(MachineType::values);
	public static final PacketCodec<io.netty.buffer.ByteBuf, MachineType> PACKET_CODEC =
			PacketCodecs.indexed(i -> values()[i], MachineType::ordinal);

	private final String name;

	MachineType(String name) {
		this.name = name;
	}

	@Override
	public String asString() {
		return name;
	}
}
