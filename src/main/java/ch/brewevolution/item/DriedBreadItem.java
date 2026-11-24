
package ch.brewevolution.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.FoodProperties;

import ch.brewevolution.init.BrewevolutionModTabs;

public class DriedBreadItem extends Item {
	public DriedBreadItem() {
		super(new Item.Properties().tab(BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB).stacksTo(64).rarity(Rarity.COMMON)
				.food((new FoodProperties.Builder()).nutrition(1).saturationMod(3f)

						.build()));
		setRegistryName("dried_bread");
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 48;
	}
}
