package ch.brewevolution.block.custom;

import ch.brewevolution.block.entity.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The alambic is copper, and ages like vanilla's copper chest: four stages of oxidation, each with a
 * waxed twin. This class is a stage that stays put — the four waxed alambics; {@link WeatheringAlambicBlock}
 * is the one that turns green.
 *
 * <p>Ageing, scraping and waxing swap the block for another alambic. The batch, the fuel and anyone's
 * open screen must survive that, so the block entity is kept across any change from one alambic to
 * another, as {@code CopperChestBlock} keeps a chest's contents.
 */
public class AlambicBlock extends MachineBlock {
	public static final MapCodec<AlambicBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
					WeatheringCopper.WeatherState.CODEC.fieldOf("weathering_state").forGetter(AlambicBlock::getWeatherState),
					propertiesCodec())
			.apply(instance, AlambicBlock::new));

	private final WeatheringCopper.WeatherState weatherState;

	public AlambicBlock(WeatheringCopper.WeatherState weatherState, Properties settings) {
		super(settings);
		this.weatherState = weatherState;
	}

	public WeatheringCopper.WeatherState getWeatherState() {
		return weatherState;
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return ModBlockEntities.createAlambic(pos, state);
	}

	/** Asked of the new block, with the state it replaces. */
	@Override
	protected boolean shouldChangedStateKeepBlockEntity(BlockState replaced) {
		return replaced.getBlock() instanceof AlambicBlock;
	}
}
