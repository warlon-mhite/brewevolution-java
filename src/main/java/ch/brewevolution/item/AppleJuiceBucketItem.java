
package ch.brewevolution.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

import ch.brewevolution.init.BrewevolutionModTabs;

public class AppleJuiceBucketItem extends Item {
	public AppleJuiceBucketItem() {
		super(new Item.Properties().tab(BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB).stacksTo(16).rarity(Rarity.COMMON));
		setRegistryName("apple_juice_bucket");
	}

	@Override
	public int getUseDuration(ItemStack itemstack) {
		return 0;
	}
}
