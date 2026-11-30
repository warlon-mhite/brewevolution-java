package ch.brewevolution.item;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModItemGroups {
	public static final CreativeModeTab BREWEVOLUTION = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
			Brewevolution.id("brewevolution"),
			FabricItemGroup.builder().icon(() -> new ItemStack(ModBlocks.BEER_MUG))
					.title(Component.translatable("itemgroup.brewevolution"))
					.displayItems((context, entries) -> {
						entries.accept(ModBlocks.BEER_BARREL);
						entries.accept(ModBlocks.ALAMBIC);
						entries.accept(ModBlocks.PRESS);

						entries.accept(ModBlocks.HOPS_SEEDS);
						entries.accept(ModItems.HOPS);
						entries.accept(ModItems.CRUSHED_APPLE);
						entries.accept(ModItems.APPLE_JUICE_BUCKET);
						entries.accept(ModItems.MOLASSES);

						entries.accept(ModItems.CHEESE);
						entries.accept(ModItems.DRIED_BREAD);
						entries.accept(ModItems.DRIED_BREAD_SLICE);
						entries.accept(ModBlocks.APERO_BOARD);

						entries.accept(ModBlocks.MUG);
						entries.accept(ModBlocks.GLASS);
						entries.accept(ModItems.HORN);
						entries.accept(ModItems.EMPTY_BOTTLE);

						entries.accept(ModBlocks.BEER_MUG);
						entries.accept(ModBlocks.KVASS_MUG);
						entries.accept(ModBlocks.MEAD_HORN);
						entries.accept(ModBlocks.CIDER_GLASS);
						entries.accept(ModBlocks.CALVADOS_GLASS);
						entries.accept(ModBlocks.RUM_GLASS);
						entries.accept(ModBlocks.VODKA_GLASS);
						entries.accept(ModBlocks.LIQUEUR_GLASS);

						entries.accept(ModBlocks.CIDER_BOTTLE);
						entries.accept(ModBlocks.CALVADOS_BOTTLE);
						entries.accept(ModBlocks.RUM_BOTTLE);
						entries.accept(ModBlocks.VODKA_BOTTLE);
						entries.accept(ModBlocks.LIQUEUR_BOTTLE);

						entries.accept(ModBlocks.BEER_SIGN);
					}).build());

	public static void registerItemGroups() {
	}
}
