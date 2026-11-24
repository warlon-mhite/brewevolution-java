
package ch.brewevolution.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

import ch.brewevolution.init.BrewevolutionModTabs;

public class EmptyBottleItem extends Item {
	public EmptyBottleItem() {
		super(new Item.Properties().tab(BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB).stacksTo(64).rarity(Rarity.COMMON));
		setRegistryName("empty_bottle");
	}

	@Override
	public int getUseDuration(ItemStack itemstack) {
		return 0;
	}
}
