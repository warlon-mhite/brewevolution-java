package ch.brewevolution.block.entity;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.block.ModBlocks;
import ch.brewevolution.recipe.MachineType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;

public class ModBlockEntities {
	public static final BlockEntityType<MachineBlockEntity> BEER_BARREL = Registry.register(
			Registries.BLOCK_ENTITY_TYPE, Brewevolution.id("beer_barrel"),
			FabricBlockEntityTypeBuilder.create(ModBlockEntities::createBeerBarrel, ModBlocks.BEER_BARREL).build(null));

	public static final BlockEntityType<MachineBlockEntity> ALAMBIC = Registry.register(
			Registries.BLOCK_ENTITY_TYPE, Brewevolution.id("alambic"),
			FabricBlockEntityTypeBuilder.create(ModBlockEntities::createAlambic, ModBlocks.ALAMBIC).build(null));

	public static final BlockEntityType<MachineBlockEntity> PRESS = Registry.register(
			Registries.BLOCK_ENTITY_TYPE, Brewevolution.id("press"),
			FabricBlockEntityTypeBuilder.create(ModBlockEntities::createPress, ModBlocks.PRESS).build(null));

	public static MachineBlockEntity createBeerBarrel(BlockPos pos, BlockState state) {
		return new MachineBlockEntity(ModBlockEntities.BEER_BARREL, MachineType.BEER_BARREL, false,
				"block.brewevolution.beer_barrel", pos, state);
	}

	public static MachineBlockEntity createAlambic(BlockPos pos, BlockState state) {
		return new MachineBlockEntity(ModBlockEntities.ALAMBIC, MachineType.ALAMBIC, true,
				"block.brewevolution.alambic", pos, state);
	}

	public static MachineBlockEntity createPress(BlockPos pos, BlockState state) {
		return new MachineBlockEntity(ModBlockEntities.PRESS, MachineType.PRESS, false,
				"block.brewevolution.press", pos, state);
	}

	public static void registerBlockEntities() {
	}
}
