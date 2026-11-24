
package ch.brewevolution.item;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;

import ch.brewevolution.procedures.PlacingFullMugProcedure;
import ch.brewevolution.procedures.DrinkingProcedure;
import ch.brewevolution.init.BrewevolutionModTabs;

public class KvassMugItem extends Item {
	public KvassMugItem() {
		super(new Item.Properties().tab(BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB).stacksTo(1).rarity(Rarity.COMMON)
				.food((new FoodProperties.Builder()).nutrition(1).saturationMod(0.2f).alwaysEat()

						.build()));
		setRegistryName("kvass_mug");
	}

	@Override
	public UseAnim getUseAnimation(ItemStack itemstack) {
		return UseAnim.DRINK;
	}

	@Override
	public InteractionResult onItemUseFirst(ItemStack itemstack, UseOnContext context) {
		PlacingFullMugProcedure.execute(context.getLevel(), context.getClickedPos().getX(), context.getClickedPos().getY(),
				context.getClickedPos().getZ(), context.getPlayer());
		return InteractionResult.PASS;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
		ItemStack retval = super.finishUsingItem(itemstack, world, entity);
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();

		DrinkingProcedure.execute(world, x, y, z, entity);
		return retval;
	}
}
