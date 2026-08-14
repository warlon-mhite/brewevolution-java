package ch.brewevolution.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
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
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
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
	public static final IntProperty SERVINGS = IntProperty.of("servings", 0, MAX_SERVINGS);

	private static final VoxelShape SHAPE = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 2.0, 15.0);

	private static final int NUTRITION = 4;
	private static final float SATURATION = 0.4f;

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
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		int servings = state.get(SERVINGS);
		if (servings == 0 || !player.canConsume(false)) {
			return ActionResult.PASS;
		}
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}

		player.getHungerManager().add(NUTRITION, SATURATION);
		world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_EAT.value(), SoundCategory.PLAYERS, 0.8f, 1f);
		world.setBlockState(pos, state.with(SERVINGS, servings - 1), Block.NOTIFY_ALL);
		return ActionResult.SUCCESS;
	}
}
