package ch.brewevolution.fabric;

import ch.brewevolution.platform.Registration;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class FabricRegistration implements Registration {
	@Override
	public <T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityFactory<? extends T> factory, Block... blocks) {
		return FabricBlockEntityTypeBuilder.<T>create(factory::create, blocks).build();
	}

	@Override
	public CreativeModeTab.Builder creativeTabBuilder() {
		return FabricItemGroup.builder();
	}

	@Override
	public void compostable(ItemLike item, float chance) {
		CompostingChanceRegistry.INSTANCE.add(item, chance);
	}

	@Override
	public void weathersInto(Block block, Block next) {
		OxidizableBlocksRegistry.registerOxidizableBlockPair(block, next);
	}

	@Override
	public void waxesInto(Block block, Block waxed) {
		OxidizableBlocksRegistry.registerWaxableBlockPair(block, waxed);
	}
}
