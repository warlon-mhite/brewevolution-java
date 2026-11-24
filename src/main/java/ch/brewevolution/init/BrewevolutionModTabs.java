
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package ch.brewevolution.init;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;

public class BrewevolutionModTabs {
	public static CreativeModeTab TAB_BREWEVOLUTION_CREATIVE_TAB;

	public static void load() {
		TAB_BREWEVOLUTION_CREATIVE_TAB = new CreativeModeTab("tabbrewevolution_creative_tab") {
			@Override
			public ItemStack makeIcon() {
				return new ItemStack(BrewevolutionModItems.FULL_MUG_ITEM);
			}

			@OnlyIn(Dist.CLIENT)
			public boolean hasSearchBar() {
				return true;
			}
		}.setBackgroundSuffix("item_search.png");
	}
}
