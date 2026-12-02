package ch.brewevolution.block.custom;

import ch.brewevolution.block.ModBlocks;
import ch.brewevolution.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A mug, horn or glass sitting on a surface. In the legacy mod every vessel existed twice — once as
 * a block and once as an {@code *_item} — and a procedure kept the two in sync on placement. Here
 * the block's own {@code BlockItem} is the item, which is what vanilla does with cake, and the
 * duplicate registrations disappear.
 */
public class VesselBlock extends HorizontalDirectionalBlock {
	public static final MapCodec<VesselBlock> CODEC = simpleCodec(VesselBlock::new);
	private static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 9.0, 11.0);

	public VesselBlock(Properties settings) {
		super(settings);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	/** Drinks do not float: the legacy blocks would happily sit on air. */
	@Override
	protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		return Block.canSupportCenter(world, pos.below(), Direction.UP);
	}

	/** And they do not keep floating either, once someone mines the table out from under them. */
	@Override
	protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess tickView,
			BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		return direction == Direction.DOWN && !canSurvive(state, world, pos)
				? Blocks.AIR.defaultBlockState()
				: super.updateShape(state, world, tickView, pos, direction, neighborPos, neighborState, random);
	}

	/**
	 * Pouring a bottle into an empty glass sitting on the table: the glass block becomes the filled
	 * one and the bottle spends one of its four servings, handing back an {@code empty_bottle} on
	 * the last. This is the legacy pour, which a shapeless craft had flattened into one glass per
	 * bottle — a quarter of the drinks the original gave you.
	 *
	 * <p>Sneaking passes, so a bottle can still be set down beside a glass rather than poured into
	 * it: sneak-to-place is the rule for every vessel in the mod.
	 */
	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		if (player.isShiftKeyDown()
				|| !state.is(ModBlocks.GLASS)
				|| !(stack.getItem() instanceof BlockItem item)
				|| !(item.getBlock() instanceof BottleBlock bottle)
				|| bottle.filledGlass() == null
				|| !player.mayBuild()) {
			return super.useItemOn(stack, state, world, pos, player, hand, hit);
		}
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		world.setBlock(pos, bottle.filledGlass().defaultBlockState().setValue(FACING, state.getValue(FACING)),
				Block.UPDATE_ALL);
		world.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.7f, 1.1f);
		spendServing(stack, player, hand);
		return InteractionResult.SUCCESS;
	}

	/** One of the bottle's four servings, tracked as durability so the slot shows what is left. */
	private static void spendServing(ItemStack bottle, Player player, InteractionHand hand) {
		if (player.isCreative()) {
			return;
		}
		if (bottle.getDamageValue() + 1 >= bottle.getMaxDamage()) {
			ItemStack empty = new ItemStack(ModItems.EMPTY_BOTTLE);
			bottle.shrink(1);
			if (bottle.isEmpty()) {
				player.setItemInHand(hand, empty);
			} else if (!player.addItem(empty)) {
				player.drop(empty, false);
			}
		} else {
			bottle.setDamageValue(bottle.getDamageValue() + 1);
		}
	}

	/**
	 * Picking a drink back up off the table. Serving a round means setting mugs down in front of
	 * people, and needing a pickaxe swing to take one again would make that unusable — so a
	 * right-click hands the vessel over, the way a lectern gives its book back.
	 *
	 * <p>Sneaking passes instead, which is what leaves room to set a second mug down beside this
	 * one: sneak-to-place is the rule for vessels everywhere in the mod (see
	 * {@link ch.brewevolution.item.DrinkableBlockItem}).
	 */
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
		if (player.isShiftKeyDown() || !player.mayBuild()) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		ItemStack drink = new ItemStack(this);
		// A placed mead horn hands back its own goat horn and what is left in it.
		BlockEntity held = world.getBlockEntity(pos);
		if (held != null) {
			drink.applyComponents(held.collectComponents());
		}
		if (!player.addItem(drink)) {
			player.drop(drink, false);
		}
		world.removeBlock(pos, false);
		world.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4f, 1.6f);
		return InteractionResult.SUCCESS;
	}
}
