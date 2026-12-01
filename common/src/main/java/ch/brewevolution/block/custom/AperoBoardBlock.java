package ch.brewevolution.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * The shared apéro board, eaten one serving at a time — cake's mechanic, applied to charcuterie.
 *
 * <p>The legacy version spent five registered blocks on this (full, three intermediate stages and
 * empty) and a procedure that swapped one for the next. It is one block with a servings property.
 */
public class AperoBoardBlock extends HorizontalDirectionalBlock {
	public static final MapCodec<AperoBoardBlock> CODEC = simpleCodec(AperoBoardBlock::new);
	public static final int MAX_SERVINGS = 4;
	/**
	 * One-based: the board disappears with its last serving rather than leaving an empty plank
	 * that cannot be picked up, refilled or removed for anything. Cake does the same.
	 */
	public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 1, MAX_SERVINGS);

	private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 2.0, 15.0);

	/**
	 * The original's +2 food and +3 saturation per serving. {@code FoodData.eat} takes a
	 * saturation <b>modifier</b>, not an amount — it adds {@code nutrition × modifier × 2} — so
	 * three saturation from two food is a modifier of 0.75.
	 */
	private static final int NUTRITION = 2;
	private static final float SATURATION_MODIFIER = 0.75f;

	public AperoBoardBlock(Properties settings) {
		super(settings);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SERVINGS, MAX_SERVINGS));
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, SERVINGS);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		return Block.canSupportCenter(world, pos.below(), Direction.UP);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess tickView,
			BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		return direction == Direction.DOWN && !canSurvive(state, world, pos)
				? Blocks.AIR.defaultBlockState()
				: super.updateShape(state, world, tickView, pos, direction, neighborPos, neighborState, random);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
		if (!player.canEat(false)) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		player.getFoodData().eat(NUTRITION, SATURATION_MODIFIER);
		world.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.8f, 1f);
		world.gameEvent(player, GameEvent.EAT, pos);
		int servings = state.getValue(SERVINGS);
		if (servings > 1) {
			world.setBlock(pos, state.setValue(SERVINGS, servings - 1), Block.UPDATE_ALL);
		} else {
			world.removeBlock(pos, false);
		}
		return InteractionResult.SUCCESS;
	}
}
