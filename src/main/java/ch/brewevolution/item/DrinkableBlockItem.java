package ch.brewevolution.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;

/**
 * A filled mug, glass or horn: mostly a drink, occasionally furniture.
 *
 * <p>{@link BlockItem#useOnBlock} tries to place first and only drinks if placement was refused,
 * which is right for cake and wrong for beer — players stand on the ground and look at the ground,
 * so the common action would put the mug down and the mod would feel like drinking was broken
 * indoors. Sneak to set one on the table; otherwise you drink it. {@code VesselBlock.onUse} passes
 * on a sneaking player for the same reason, so a mug can be placed beside one already there.
 */
public class DrinkableBlockItem extends BlockItem {
	public DrinkableBlockItem(Block block, Settings settings) {
		super(block, settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		PlayerEntity player = context.getPlayer();
		if (player != null && !player.isSneaking()) {
			return use(context.getWorld(), player, context.getHand()).getResult();
		}
		return super.useOnBlock(context);
	}
}
