package ch.brewevolution.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.tick.ScheduledTickView;
import org.jetbrains.annotations.Nullable;

/**
 * The shared apéro board, eaten one serving at a time — cake's mechanic, applied to charcuterie.
 *
 * <p>The legacy version spent five registered blocks on this (full, three intermediate stages and
 * empty) and a procedure that swapped one for the next. It is one block with a servings property.
 */
public class AperoBoardBlock extends HorizontalFacingBlock {
	public static final MapCodec<AperoBoardBlock> CODEC = createCodec(AperoBoardBlock::new);
	public static final int MAX_SERVINGS = 4;
	/**
	 * One-based: the board disappears with its last serving rather than leaving an empty plank
	 * that cannot be picked up, refilled or removed for anything. Cake does the same.
	 */
	public static final IntProperty SERVINGS = IntProperty.of("servings", 1, MAX_SERVINGS);

	private static final VoxelShape SHAPE = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 2.0, 15.0);

	/**
	 * The original's +2 food and +3 saturation per serving. {@code HungerManager.add} takes a
	 * saturation <b>modifier</b>, not an amount — it adds {@code nutrition × modifier × 2} — so
	 * three saturation from two food is a modifier of 0.75.
	 */
	private static final int NUTRITION = 2;
	private static final float SATURATION_MODIFIER = 0.75f;

	public AperoBoardBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(SERVINGS, MAX_SERVINGS));
	}

	@Override
	protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(FACING, SERVINGS);
	}

	@Override
	public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
		return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
		return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
	}

	@Override
	protected BlockState getStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView tickView,
			BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, Random random) {
		return direction == Direction.DOWN && !canPlaceAt(state, world, pos)
				? Blocks.AIR.getDefaultState()
				: super.getStateForNeighborUpdate(state, world, tickView, pos, direction, neighborPos, neighborState, random);
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (!player.canConsume(false)) {
			return ActionResult.PASS;
		}
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}

		player.getHungerManager().add(NUTRITION, SATURATION_MODIFIER);
		world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_EAT.value(), SoundCategory.PLAYERS, 0.8f, 1f);
		world.emitGameEvent(player, GameEvent.EAT, pos);
		int servings = state.get(SERVINGS);
		if (servings > 1) {
			world.setBlockState(pos, state.with(SERVINGS, servings - 1), Block.NOTIFY_ALL);
		} else {
			world.removeBlock(pos, false);
		}
		return ActionResult.SUCCESS;
	}
}
