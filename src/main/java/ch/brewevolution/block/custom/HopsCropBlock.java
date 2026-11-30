package ch.brewevolution.block.custom;

import ch.brewevolution.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Hops. Eight growth stages, exactly as before — but as eight states of one block instead of eight
 * registered blocks each carrying its own block entity. Extending {@link CropBlock} also hands us
 * farmland checks, trampling and light requirements for free, all of which the legacy version
 * reimplemented by hand in tick procedures.
 *
 * <p>Bone meal is deliberately refused. The mod's own description lists it as a property of the
 * crop — hops take their time — and {@link CropBlock} would otherwise grant it automatically.
 */
public class HopsCropBlock extends CropBlock {
	public HopsCropBlock(Properties settings) {
		super(settings);
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return ModBlocks.HOPS_SEEDS;
	}

	/** Bone meal never gets past this, so {@code canGrow} and {@code grow} need no overrides. */
	@Override
	public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state) {
		return false;
	}
}
