package ch.brewevolution.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Only there so the client has something to draw the drink's moving surface from: it stores
 * nothing, has no ticker and sends nothing, so a table of full mugs costs the server no more than
 * the blocks themselves. The animation runs on the client's clock alone.
 */
public class FilledMugBlockEntity extends BlockEntity {
	public FilledMugBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.FILLED_MUG, pos, state);
	}
}
