package ch.brewevolution.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Nullable;

/**
 * The tavern sign. It comes two ways, as it always has: flat against a wall, or hanging in the
 * middle of the block when there is something overhead to hang it from.
 *
 * <p>The legacy version spent two registered blocks and a placement procedure on that choice —
 * {@code beer_sign} with the centred model and {@code beer_sign_on_wall} with the flush one, picked
 * by testing whether the block above was air. That rule is kept; it is one boolean property here
 * instead of two blocks, and the facing property replaces the procedure's four copy-pasted branches.
 */
public class BeerSignBlock extends HorizontalFacingBlock {
	public static final MapCodec<BeerSignBlock> CODEC = createCodec(BeerSignBlock::new);

	/** True under a ceiling: the sign hangs centred rather than sitting flat on the wall. */
	public static final BooleanProperty HANGING = BooleanProperty.of("hanging");

	private static final VoxelShape WALL_NORTH = Block.createCuboidShape(0.0, 0.0, 14.0, 16.0, 16.0, 16.0);
	private static final VoxelShape WALL_SOUTH = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 16.0, 2.0);
	private static final VoxelShape WALL_WEST = Block.createCuboidShape(14.0, 0.0, 0.0, 16.0, 16.0, 16.0);
	private static final VoxelShape WALL_EAST = Block.createCuboidShape(0.0, 0.0, 0.0, 2.0, 16.0, 16.0);
	/** The hanging model sits in the middle of the block, so its shape is the same either way round. */
	private static final VoxelShape HANGING_NORTH_SOUTH = Block.createCuboidShape(0.0, 0.0, 7.0, 16.0, 16.0, 9.0);
	private static final VoxelShape HANGING_EAST_WEST = Block.createCuboidShape(7.0, 0.0, 0.0, 9.0, 16.0, 16.0);

	public BeerSignBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(HANGING, false));
	}

	@Override
	protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(FACING, HANGING);
	}

	@Override
	public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
		boolean hanging = !ctx.getWorld().getBlockState(ctx.getBlockPos().up()).isAir();
		return getDefaultState()
				.with(FACING, ctx.getHorizontalPlayerFacing().getOpposite())
				.with(HANGING, hanging);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		Direction facing = state.get(FACING);
		if (state.get(HANGING)) {
			return facing.getAxis() == Direction.Axis.X ? HANGING_EAST_WEST : HANGING_NORTH_SOUTH;
		}
		return switch (facing) {
			case SOUTH -> WALL_SOUTH;
			case WEST -> WALL_WEST;
			case EAST -> WALL_EAST;
			default -> WALL_NORTH;
		};
	}
}
