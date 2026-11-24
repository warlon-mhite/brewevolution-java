
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package ch.brewevolution.init;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.ArrayList;

import ch.brewevolution.block.entity.PressBlockEntity;
import ch.brewevolution.block.entity.HopsCropStage7BlockEntity;
import ch.brewevolution.block.entity.HopsCropStage6BlockEntity;
import ch.brewevolution.block.entity.HopsCropStage5BlockEntity;
import ch.brewevolution.block.entity.HopsCropStage4BlockEntity;
import ch.brewevolution.block.entity.HopsCropStage3BlockEntity;
import ch.brewevolution.block.entity.HopsCropStage2BlockEntity;
import ch.brewevolution.block.entity.HopsCropStage1BlockEntity;
import ch.brewevolution.block.entity.HopsCropStage0BlockEntity;
import ch.brewevolution.block.entity.BeerBarrelBlockEntity;
import ch.brewevolution.block.entity.AlambicBlockEntity;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class BrewevolutionModBlockEntities {
	private static final List<BlockEntityType<?>> REGISTRY = new ArrayList<>();
	public static final BlockEntityType<?> BEER_BARREL = register("brewevolution:beer_barrel", BrewevolutionModBlocks.BEER_BARREL,
			BeerBarrelBlockEntity::new);
	public static final BlockEntityType<?> PRESS = register("brewevolution:press", BrewevolutionModBlocks.PRESS, PressBlockEntity::new);
	public static final BlockEntityType<?> ALAMBIC = register("brewevolution:alambic", BrewevolutionModBlocks.ALAMBIC, AlambicBlockEntity::new);
	public static final BlockEntityType<?> HOPS_CROP_STAGE_0 = register("brewevolution:hops_crop_stage_0", BrewevolutionModBlocks.HOPS_CROP_STAGE_0,
			HopsCropStage0BlockEntity::new);
	public static final BlockEntityType<?> HOPS_CROP_STAGE_1 = register("brewevolution:hops_crop_stage_1", BrewevolutionModBlocks.HOPS_CROP_STAGE_1,
			HopsCropStage1BlockEntity::new);
	public static final BlockEntityType<?> HOPS_CROP_STAGE_2 = register("brewevolution:hops_crop_stage_2", BrewevolutionModBlocks.HOPS_CROP_STAGE_2,
			HopsCropStage2BlockEntity::new);
	public static final BlockEntityType<?> HOPS_CROP_STAGE_3 = register("brewevolution:hops_crop_stage_3", BrewevolutionModBlocks.HOPS_CROP_STAGE_3,
			HopsCropStage3BlockEntity::new);
	public static final BlockEntityType<?> HOPS_CROP_STAGE_4 = register("brewevolution:hops_crop_stage_4", BrewevolutionModBlocks.HOPS_CROP_STAGE_4,
			HopsCropStage4BlockEntity::new);
	public static final BlockEntityType<?> HOPS_CROP_STAGE_5 = register("brewevolution:hops_crop_stage_5", BrewevolutionModBlocks.HOPS_CROP_STAGE_5,
			HopsCropStage5BlockEntity::new);
	public static final BlockEntityType<?> HOPS_CROP_STAGE_6 = register("brewevolution:hops_crop_stage_6", BrewevolutionModBlocks.HOPS_CROP_STAGE_6,
			HopsCropStage6BlockEntity::new);
	public static final BlockEntityType<?> HOPS_CROP_STAGE_7 = register("brewevolution:hops_crop_stage_7", BrewevolutionModBlocks.HOPS_CROP_STAGE_7,
			HopsCropStage7BlockEntity::new);

	private static BlockEntityType<?> register(String registryname, Block block, BlockEntityType.BlockEntitySupplier<?> supplier) {
		BlockEntityType<?> blockEntityType = BlockEntityType.Builder.of(supplier, block).build(null).setRegistryName(registryname);
		REGISTRY.add(blockEntityType);
		return blockEntityType;
	}

	@SubscribeEvent
	public static void registerTileEntity(RegistryEvent.Register<BlockEntityType<?>> event) {
		event.getRegistry().registerAll(REGISTRY.toArray(new BlockEntityType[0]));
	}
}
