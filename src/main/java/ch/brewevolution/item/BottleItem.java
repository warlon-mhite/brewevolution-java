package ch.brewevolution.item;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;

/**
 * A full bottle. It holds four servings, spent one at a time by pouring into a placed glass, and
 * carries them as durability so the bar in the slot shows how much is left.
 *
 * <p>Placement is refused once the bottle has been opened. A vessel block has no block entity — the
 * damage could not survive being set on a table, so a part-poured bottle placed and picked up again
 * would come back full, which is an infinite drink. Sealed bottles still make fine shelf dressing.
 */
public class BottleItem extends BlockItem {
	public BottleItem(Block block, Settings settings) {
		super(block, settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		if (context.getStack().isDamaged()) {
			return ActionResult.PASS;
		}
		return super.useOnBlock(context);
	}
}
