package ch.brewevolution.item;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/**
 * A full bottle. It holds four servings, spent one at a time by pouring into a placed glass, and
 * carries them as durability so the bar in the slot shows how much is left.
 *
 * <p>Placement is refused once the bottle has been opened. A vessel block has no block entity — the
 * damage could not survive being set on a table, so a part-poured bottle placed and picked up again
 * would come back full, which is an infinite drink. Sealed bottles still make fine shelf dressing.
 */
public class BottleItem extends BlockItem {
	public BottleItem(Block block, Properties settings) {
		super(block, settings);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getItemInHand().isDamaged()) {
			return InteractionResult.PASS;
		}
		return super.useOn(context);
	}
}
