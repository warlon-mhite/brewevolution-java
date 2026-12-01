package ch.brewevolution.item;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/**
 * A filled mug, glass or horn: mostly a drink, occasionally furniture.
 *
 * <p>{@link BlockItem#useOn} tries to place first and only drinks if placement was refused,
 * which is right for cake and wrong for beer — players stand on the ground and look at the ground,
 * so the common action would put the mug down and the mod would feel like drinking was broken
 * indoors. Sneak to set one on the table; otherwise you drink it. {@code VesselBlock.useWithoutItem} passes
 * on a sneaking player for the same reason, so a mug can be placed beside one already there.
 */
public class DrinkableBlockItem extends BlockItem {
	public DrinkableBlockItem(Block block, Properties settings) {
		super(block, settings);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player != null && !player.isShiftKeyDown()) {
			return use(context.getLevel(), player, context.getHand()).getResult();
		}
		return super.useOn(context);
	}
}
