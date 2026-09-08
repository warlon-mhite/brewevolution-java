package ch.brewevolution.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import java.util.function.Supplier;

/**
 * Same as a {@link VesselBlock}, but tall enough to be a bottle — and it knows which glass it pours
 * into, which is what {@link VesselBlock#onUseWithItem} needs to serve a round from one bottle.
 *
 * <p>The glass arrives as a {@link Supplier} because the bottles and the filled glasses are
 * registered from the same class initialiser and the glasses come first only by convention; a
 * supplier means neither has to be built before the other.
 */
public class BottleBlock extends VesselBlock {
	public static final MapCodec<BottleBlock> CODEC = createCodec(BottleBlock::new);
	private static final VoxelShape SHAPE = Block.createCuboidShape(6.0, 0.0, 6.0, 10.0, 13.0, 10.0);

	private final Supplier<Block> filledGlass;

	public BottleBlock(Settings settings) {
		this(settings, () -> null);
	}

	public BottleBlock(Settings settings, Supplier<Block> filledGlass) {
		super(settings);
		this.filledGlass = filledGlass;
	}

	/** The glass this bottle fills, or null for a bottle that pours into nothing. */
	public Block filledGlass() {
		return filledGlass.get();
	}

	@Override
	protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}
}
