package ch.brewevolution.block.custom;

import ch.brewevolution.block.entity.MeadHornBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A placed mead horn: a vessel that remembers which goat horn it is and how much is left in it. */
public class MeadHornBlock extends VesselBlock implements EntityBlock {
	public static final MapCodec<MeadHornBlock> CODEC = simpleCodec(MeadHornBlock::new);

	public MeadHornBlock(Properties settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MeadHornBlockEntity(pos, state);
	}
}
