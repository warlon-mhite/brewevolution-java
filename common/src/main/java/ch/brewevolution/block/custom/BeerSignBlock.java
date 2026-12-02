package ch.brewevolution.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * The tavern sign. It comes two ways, as it always has: flat against a wall, or hanging on two chains
 * in the middle of the block, under something that holds it.
 *
 * <p>The legacy version spent two registered blocks and a placement procedure on that choice —
 * {@code beer_sign} with the centred model and {@code beer_sign_on_wall} with the flush one, picked
 * by testing whether the block above was air. Here it is one boolean property instead of two blocks,
 * and the form is picked the way vanilla picks between its ceiling and wall hanging signs: by the face
 * clicked, then by where the player looks. Each form needs what vanilla's needs to stay up, and drops
 * when that goes: the hanging one a block above that can carry it at its centre
 * ({@code CeilingHangingSignBlock}), the flat one a solid block behind it ({@code WallSignBlock}).
 *
 * <p>Under something narrower than a full block (a fence post, a wall top) the hanging sign's two chains
 * would hang beside it, holding nothing; there it is {@link #ATTACHED} and its chains meet above the
 * middle of the board instead, in a V, as vanilla's ceiling hanging sign does.
 */
public class BeerSignBlock extends HorizontalDirectionalBlock {
	public static final MapCodec<BeerSignBlock> CODEC = simpleCodec(BeerSignBlock::new);

	/** True under a ceiling: the sign hangs centred rather than sitting flat on the wall. */
	public static final BooleanProperty HANGING = BooleanProperty.create("hanging");

	/**
	 * Hanging only: the chains meet in a V over the middle of the board. Set once, at placement, by vanilla's
	 * rule for its ceiling hanging sign: the face above is not full, or the player sneaks. Never on a flat sign.
	 */
	public static final BooleanProperty ATTACHED = BooleanProperty.create("attached");

	private static final VoxelShape WALL_NORTH = Block.box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0);
	private static final VoxelShape WALL_SOUTH = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0);
	private static final VoxelShape WALL_WEST = Block.box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0);
	private static final VoxelShape WALL_EAST = Block.box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0);
	/** The hanging model sits in the middle of the block, so its shape is the same either way round. */
	private static final VoxelShape HANGING_NORTH_SOUTH = Block.box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0);
	private static final VoxelShape HANGING_EAST_WEST = Block.box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0);

	public BeerSignBlock(Properties settings) {
		super(settings);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HANGING, false)
				.setValue(ATTACHED, false));
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HANGING, ATTACHED);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
		// The directions come with the side of the clicked face first, then in the order the player looks:
		// up means hanging from the block above, a side means flat against the block there.
		// Each model shows its mug on a different face: the flat one on its north face, the hanging one on
		// its south face. So the flat sign faces away from its wall and the hanging one takes the player's
		// own direction; either way the mug faces whoever placed it, and `facing` keeps the meaning the
		// legacy blocks gave it, so the values old worlds hold carry over unchanged.
		Direction look = ctx.getHorizontalDirection();
		for (Direction toward : ctx.getNearestLookingDirections()) {
			BlockState state;
			if (toward == Direction.UP) {
				BlockPos abovePos = ctx.getClickedPos().above();
				BlockState above = ctx.getLevel().getBlockState(abovePos);
				boolean attached = !Block.isFaceFull(above.getCollisionShape(ctx.getLevel(), abovePos), Direction.DOWN)
						|| ctx.isSecondaryUseActive();
				state = defaultBlockState().setValue(FACING, look).setValue(HANGING, true).setValue(ATTACHED, attached);
			} else if (toward.getAxis().isHorizontal()) {
				state = defaultBlockState().setValue(FACING, toward.getOpposite()).setValue(HANGING, false);
			} else {
				continue;
			}
			if (state.canSurvive(ctx.getLevel(), ctx.getClickedPos())) {
				return state;
			}
		}
		return null;
	}

	/** Where the sign is held from: the block above a hanging one, the wall behind a flat one. */
	private static Direction supportSide(BlockState state) {
		return state.getValue(HANGING) ? Direction.UP : state.getValue(FACING).getOpposite();
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockPos supportPos = pos.relative(supportSide(state));
		BlockState support = level.getBlockState(supportPos);
		return state.getValue(HANGING)
				? support.isFaceSturdy(level, supportPos, Direction.DOWN, SupportType.CENTER)
				: support.isSolid();
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		if (direction == supportSide(state) && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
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
