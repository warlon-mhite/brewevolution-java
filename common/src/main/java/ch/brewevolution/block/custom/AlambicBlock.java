package ch.brewevolution.block.custom;

import ch.brewevolution.block.entity.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The alambic is copper, and ages like vanilla's copper blocks: four stages of oxidation, each with a
 * waxed twin. This class is a stage that stays put — the four waxed alambics; {@link WeatheringAlambicBlock}
 * is the one that turns green.
 *
 * <p>Ageing, scraping and waxing swap the block for another alambic. The batch, the fuel and anyone's
 * open screen must survive that, so the block entity is kept across any change from one alambic to
 * another (on 1.21.11, vanilla's copper chest does the same).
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

	/**
	 * 1.21.1 has no hook for the new block to keep the old one's block entity: the old block removes it
	 * here, and {@link MachineBlock} drops the contents first. Becoming another alambic is neither: the
	 * block entity stays, and the chunk hands it the new state.
	 */
	@Override
	protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
		if (!(newState.getBlock() instanceof AlambicBlock)) {
			super.onRemove(state, world, pos, newState, moved);
		}
	}
}
