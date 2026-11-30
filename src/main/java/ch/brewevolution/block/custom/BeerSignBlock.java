package ch.brewevolution.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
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
public class BeerSignBlock extends HorizontalDirectionalBlock {
	public static final MapCodec<BeerSignBlock> CODEC = simpleCodec(BeerSignBlock::new);

	/** True under a ceiling: the sign hangs centred rather than sitting flat on the wall. */
	public static final BooleanProperty HANGING = BooleanProperty.create("hanging");

	private static final VoxelShape WALL_NORTH = Block.box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0);
	private static final VoxelShape WALL_SOUTH = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0);
	private static final VoxelShape WALL_WEST = Block.box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0);
	private static final VoxelShape WALL_EAST = Block.box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0);
	/** The hanging model sits in the middle of the block, so its shape is the same either way round. */
	private static final VoxelShape HANGING_NORTH_SOUTH = Block.box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0);
	private static final VoxelShape HANGING_EAST_WEST = Block.box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0);

	public BeerSignBlock(Properties settings) {
		super(settings);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HANGING, false));
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HANGING);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
		boolean hanging = !ctx.getLevel().getBlockState(ctx.getClickedPos().above()).isAir();
		return defaultBlockState()
				.setValue(FACING, ctx.getHorizontalDirection().getOpposite())
				.setValue(HANGING, hanging);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		Direction facing = state.getValue(FACING);
		if (state.getValue(HANGING)) {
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
