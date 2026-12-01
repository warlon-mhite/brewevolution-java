package ch.brewevolution.recipe;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * Which machine a fermenting recipe belongs to. Written as {@code "machine": "alambic"} in JSON.
 *
 * <p>It also carries what differs between the three machines, so the block entity, the screen
 * handler and the screen all read it from one place instead of being told separately.
 */
public enum MachineType implements StringRepresentable {
	BEER_BARREL("beer_barrel", false),
	ALAMBIC("alambic", true),
	PRESS("press", false);

	/** Cached: {@code values()} clones the array on every call, and the packet codec is hot. */
	private static final MachineType[] VALUES = values();

	public static final Codec<MachineType> CODEC = StringRepresentable.fromEnum(MachineType::values);

	/**
	 * Server to client only, but an index off the end would still be an
	 * {@code ArrayIndexOutOfBoundsException} on the network thread, so it is clamped rather than
	 * trusted.
	 */
	public static final StreamCodec<ByteBuf, MachineType> PACKET_CODEC = ByteBufCodecs.idMapper(
			index -> index >= 0 && index < VALUES.length ? VALUES[index] : BEER_BARREL,
			MachineType::ordinal);

	private final String name;
	private final boolean burnsFuel;

	MachineType(String name, boolean burnsFuel) {
		this.name = name;
		this.burnsFuel = burnsFuel;
	}

	/** Only the alambic needs a fire under it; the barrel and the press work cold. */
	public boolean burnsFuel() {
		return burnsFuel;
	}

	public String translationKey() {
		return "block.brewevolution." + name;
	}

	@Override
	public String getSerializedName() {
		return name;
	}
}
