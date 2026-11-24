
package ch.brewevolution.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.FoodProperties;

import ch.brewevolution.init.BrewevolutionModTabs;

public class FullDriedBreadItem extends Item {
	public FullDriedBreadItem() {
		super(new Item.Properties().tab(BrewevolutionModTabs.TAB_BREWEVOLUTION_CREATIVE_TAB).stacksTo(64).rarity(Rarity.COMMON)
				.food((new FoodProperties.Builder()).nutrition(3).saturationMod(3.5f)

						.build()));
		setRegistryName("full_dried_bread");
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 64;
	}
}
