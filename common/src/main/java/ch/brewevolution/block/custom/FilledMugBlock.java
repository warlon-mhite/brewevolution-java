package ch.brewevolution.block.custom;

import ch.brewevolution.block.entity.FilledMugBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A full mug set down on a table: beer or kvass whose surface rises and falls, whose head of foam
 * breathes and which now and then runs a drop down the side. The block model holds the mug; the
 * moving parts are drawn by the client from the block entity, which carries no data and never ticks.
 */
public class FilledMugBlock extends VesselBlock implements EntityBlock {
	public static final MapCodec<FilledMugBlock> CODEC = simpleCodec(FilledMugBlock::new);

	public FilledMugBlock(Properties settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FilledMugBlockEntity(pos, state);
	}
}
