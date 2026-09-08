package ch.brewevolution.block.custom;

import ch.brewevolution.block.ModBlocks;
import ch.brewevolution.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;
import org.jetbrains.annotations.Nullable;

/**
 * A mug, horn or glass sitting on a surface. In the legacy mod every vessel existed twice — once as
 * a block and once as an {@code *_item} — and a procedure kept the two in sync on placement. Here
 * the block's own {@code BlockItem} is the item, which is what vanilla does with cake, and the
 * duplicate registrations disappear.
 */
public class VesselBlock extends HorizontalFacingBlock {
	public static final MapCodec<VesselBlock> CODEC = createCodec(VesselBlock::new);
	private static final VoxelShape SHAPE = Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 9.0, 11.0);

	public VesselBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(FACING, Direction.NORTH));
	}

	@Override
	protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
		return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	/** Drinks do not float: the legacy blocks would happily sit on air. */
	@Override
	protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
		return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
	}

	/** And they do not keep floating either, once someone mines the table out from under them. */
	@Override
	protected BlockState getStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView tickView,
			BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, Random random) {
		return direction == Direction.DOWN && !canPlaceAt(state, world, pos)
				? Blocks.AIR.getDefaultState()
				: super.getStateForNeighborUpdate(state, world, tickView, pos, direction, neighborPos, neighborState, random);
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
	protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
			PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (player.isSneaking()
				|| !state.isOf(ModBlocks.GLASS)
				|| !(stack.getItem() instanceof BlockItem item)
				|| !(item.getBlock() instanceof BottleBlock bottle)
				|| bottle.filledGlass() == null
				|| !player.canModifyBlocks()) {
			return super.onUseWithItem(stack, state, world, pos, player, hand, hit);
		}
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}

		world.setBlockState(pos, bottle.filledGlass().getDefaultState().with(FACING, state.get(FACING)),
				Block.NOTIFY_ALL);
		world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_EMPTY, SoundCategory.BLOCKS, 0.7f, 1.1f);
		spendServing(stack, player, hand);
		return ActionResult.SUCCESS;
	}

	/** One of the bottle's four servings, tracked as durability so the slot shows what is left. */
	private static void spendServing(ItemStack bottle, PlayerEntity player, Hand hand) {
		if (player.isCreative()) {
			return;
		}
		if (bottle.getDamage() + 1 >= bottle.getMaxDamage()) {
			ItemStack empty = new ItemStack(ModItems.EMPTY_BOTTLE);
			bottle.decrement(1);
			if (bottle.isEmpty()) {
				player.setStackInHand(hand, empty);
			} else if (!player.giveItemStack(empty)) {
				player.dropItem(empty, false);
			}
		} else {
			bottle.setDamage(bottle.getDamage() + 1);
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
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (player.isSneaking() || !player.canModifyBlocks()) {
			return ActionResult.PASS;
		}
		if (world.isClient()) {
			return ActionResult.SUCCESS;
		}
		ItemStack drink = new ItemStack(this);
		if (!player.giveItemStack(drink)) {
			player.dropItem(drink, false);
		}
		world.removeBlock(pos, false);
		world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.4f, 1.6f);
		return ActionResult.SUCCESS;
	}
}
