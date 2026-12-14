package ch.brewevolution.block.entity;

import ch.brewevolution.Brewevolution;
import ch.brewevolution.block.ModBlocks;
import ch.brewevolution.platform.Services;
import ch.brewevolution.recipe.MachineType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ModBlockEntities {
	public static final BlockEntityType<MachineBlockEntity> BEER_BARREL = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, Brewevolution.id("beer_barrel"),
			Services.REGISTRATION.blockEntityType(ModBlockEntities::createBeerBarrel, ModBlocks.BEER_BARREL));

	public static final BlockEntityType<MachineBlockEntity> ALAMBIC = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, Brewevolution.id("alambic"),
			// Every stage and its waxed twin: the block entity outlives each change between them.
			Services.REGISTRATION.blockEntityType(ModBlockEntities::createAlambic, ModBlocks.ALAMBICS));

	public static final BlockEntityType<MachineBlockEntity> PRESS = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, Brewevolution.id("press"),
			Services.REGISTRATION.blockEntityType(ModBlockEntities::createPress, ModBlocks.PRESS));

	/** A placed mead horn, holding the goat horn it was brewed in and the servings left. */
	public static final BlockEntityType<MeadHornBlockEntity> MEAD_HORN = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, Brewevolution.id("mead_horn"),
			Services.REGISTRATION.blockEntityType(MeadHornBlockEntity::new, ModBlocks.MEAD_HORN));

	/** A full beer or kvass mug set down: no data, only something for the client to draw the drink from. */
	public static final BlockEntityType<FilledMugBlockEntity> FILLED_MUG = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, Brewevolution.id("filled_mug"),
			Services.REGISTRATION.blockEntityType(FilledMugBlockEntity::new, ModBlocks.BEER_MUG, ModBlocks.KVASS_MUG));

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
