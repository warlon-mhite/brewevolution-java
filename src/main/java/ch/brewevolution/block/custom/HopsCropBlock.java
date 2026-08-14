package ch.brewevolution.block.custom;

import ch.brewevolution.block.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.item.ItemConvertible;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.WorldView;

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
	public HopsCropBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected ItemConvertible getSeedsItem() {
		return ModBlocks.HOPS_SEEDS;
	}

	@Override
	public boolean isFertilizable(WorldView world, BlockPos pos, BlockState state) {
		return false;
	}

	@Override
	public boolean canGrow(net.minecraft.world.World world, Random random, BlockPos pos, BlockState state) {
		return false;
	}

	@Override
	public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state) {
		// No-op: bone meal does nothing to hops.
	}
}
