package ch.brewevolution.item;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public class ModItemGroups {
	public static final ItemGroup BREWEVOLUTION = Registry.register(Registries.ITEM_GROUP,
			Brewevolution.id("brewevolution"),
			FabricItemGroup.builder().icon(() -> new ItemStack(ModBlocks.BEER_MUG))
					.displayName(Text.translatable("itemgroup.brewevolution"))
					.entries((context, entries) -> {
						entries.add(ModBlocks.BEER_BARREL);
						entries.add(ModBlocks.ALAMBIC);
						entries.add(ModBlocks.PRESS);

						entries.add(ModBlocks.HOPS_SEEDS);
						entries.add(ModItems.HOPS);
						entries.add(ModItems.CRUSHED_APPLE);
						entries.add(ModItems.APPLE_JUICE_BUCKET);
						entries.add(ModItems.MOLASSES);

						entries.add(ModItems.CHEESE);
						entries.add(ModItems.DRIED_BREAD);
						entries.add(ModItems.DRIED_BREAD_SLICE);
						entries.add(ModBlocks.APERO_BOARD);

						entries.add(ModBlocks.MUG);
						entries.add(ModBlocks.GLASS);
						entries.add(ModItems.HORN);
						entries.add(ModItems.EMPTY_BOTTLE);

						entries.add(ModBlocks.BEER_MUG);
						entries.add(ModBlocks.KVASS_MUG);
						entries.add(ModBlocks.MEAD_HORN);
						entries.add(ModBlocks.CIDER_GLASS);
						entries.add(ModBlocks.CALVADOS_GLASS);
						entries.add(ModBlocks.RUM_GLASS);
						entries.add(ModBlocks.VODKA_GLASS);
						entries.add(ModBlocks.LIQUEUR_GLASS);

						entries.add(ModBlocks.CIDER_BOTTLE);
						entries.add(ModBlocks.CALVADOS_BOTTLE);
						entries.add(ModBlocks.RUM_BOTTLE);
						entries.add(ModBlocks.VODKA_BOTTLE);
						entries.add(ModBlocks.LIQUEUR_BOTTLE);

						entries.add(ModBlocks.BEER_SIGN);
					}).build());

	public static void registerItemGroups() {
	}
}
