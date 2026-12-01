package ch.brewevolution.block.custom;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Same as a {@link VesselBlock}, but tall enough to be a bottle — and it knows which glass it pours
 * into, which is what {@link VesselBlock#useItemOn} needs to serve a round from one bottle.
 *
 * <p>The glass arrives as a {@link Supplier} because the bottles and the filled glasses are
 * registered from the same class initialiser and the glasses come first only by convention; a
 * supplier means neither has to be built before the other.
 */
public class BottleBlock extends VesselBlock {
	public static final MapCodec<BottleBlock> CODEC = simpleCodec(BottleBlock::new);
	private static final VoxelShape SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 13.0, 10.0);

	private final Supplier<Block> filledGlass;

	public BottleBlock(Properties settings) {
		this(settings, () -> null);
	}

	public BottleBlock(Properties settings, Supplier<Block> filledGlass) {
		super(settings);
		this.filledGlass = filledGlass;
	}

	/** The glass this bottle fills, or null for a bottle that pours into nothing. */
	public Block filledGlass() {
		return filledGlass.get();
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
