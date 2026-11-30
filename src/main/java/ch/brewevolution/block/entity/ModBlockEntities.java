package ch.brewevolution.block.entity;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.block.ModBlocks;
import ch.brewevolution.recipe.MachineType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ModBlockEntities {
	public static final BlockEntityType<MachineBlockEntity> BEER_BARREL = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, Brewevolution.id("beer_barrel"),
			FabricBlockEntityTypeBuilder.create(ModBlockEntities::createBeerBarrel, ModBlocks.BEER_BARREL).build());

	public static final BlockEntityType<MachineBlockEntity> ALAMBIC = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, Brewevolution.id("alambic"),
			FabricBlockEntityTypeBuilder.create(ModBlockEntities::createAlambic, ModBlocks.ALAMBIC).build());

	public static final BlockEntityType<MachineBlockEntity> PRESS = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, Brewevolution.id("press"),
			FabricBlockEntityTypeBuilder.create(ModBlockEntities::createPress, ModBlocks.PRESS).build());

	public static MachineBlockEntity createBeerBarrel(BlockPos pos, BlockState state) {
		return new MachineBlockEntity(ModBlockEntities.BEER_BARREL, MachineType.BEER_BARREL, pos, state);
	}

	public static MachineBlockEntity createAlambic(BlockPos pos, BlockState state) {
		return new MachineBlockEntity(ModBlockEntities.ALAMBIC, MachineType.ALAMBIC, pos, state);
	}

	public static MachineBlockEntity createPress(BlockPos pos, BlockState state) {
		return new MachineBlockEntity(ModBlockEntities.PRESS, MachineType.PRESS, pos, state);
	}

	public static void registerBlockEntities() {
	}
}
