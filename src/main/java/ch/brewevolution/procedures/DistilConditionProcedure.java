package ch.brewevolution.procedures;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;

public class DistilConditionProcedure {
	public static boolean execute(LevelAccessor world, double x, double y, double z) {
		double brewingTime = 0;
		if ((new Object() {
			public String getValue(LevelAccessor world, BlockPos pos, String tag) {
				BlockEntity blockEntity = world.getBlockEntity(pos);
				if (blockEntity != null)
					return blockEntity.getTileData().getString(tag);
				return "";
			}
		}.getValue(world, new BlockPos((int) x, (int) y, (int) z), "distillingStatus")).equals("distilled")) {
			return true;
		}
		return false;
	}
}
