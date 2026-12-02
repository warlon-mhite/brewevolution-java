package ch.brewevolution.block.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An unwaxed alambic: oxidises on random ticks at vanilla's copper rate, and so takes part in every
 * vanilla rule that looks for {@link WeatheringCopper} — an axe scrapes a stage off, honeycomb waxes it,
 * lightning cleans it (all the way when it is struck, a stage at a time beside a struck rod), and its
 * neighbours' ages slow or speed it like any copper block.
 *
 * <p>Which block comes next is the game's own table, not this class's: each loader's oxidation registry
 * (Fabric) or data map (NeoForge), filled from {@code ModBlocks}. The axe and honeycomb read the same
 * table, so all of them agree.
 */
public class WeatheringAlambicBlock extends AlambicBlock implements WeatheringCopper {
	public static final MapCodec<WeatheringAlambicBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
					WeatheringCopper.WeatherState.CODEC.fieldOf("weathering_state").forGetter(AlambicBlock::getWeatherState),
					propertiesCodec())
			.apply(instance, WeatheringAlambicBlock::new));

	public WeatheringAlambicBlock(WeatheringCopper.WeatherState weatherState, Properties settings) {
		super(weatherState, settings);
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	/**
	 * Vanilla asks its table here, but a state's ticking flag is cached when the block is registered —
	 * before the mod has told the loader which alambic follows which. The stage alone answers the same
	 * question without that race: only the oxidised alambic has nowhere left to go.
	 */
	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return getWeatherState() != WeatheringCopper.WeatherState.OXIDIZED;
	}

	/**
	 * Unlike the copper chest, an alambic ages with its screen open: the menu is bound to the block
	 * entity, which the change keeps, so nothing a player is doing is interrupted.
	 */
	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		changeOverTime(state, level, pos, random);
	}

	@Override
	public WeatheringCopper.WeatherState getAge() {
		return getWeatherState();
	}
}
