package ch.brewevolution.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What the mod registers that vanilla gives no public way to register, or that each loader keeps a
 * table of its own for. Called while the mod's content is being registered.
 */
public interface Registration {

	/** A block entity type for {@code blocks}; vanilla's constructor is not open to mods. */
	<T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityFactory<? extends T> factory, Block... blocks);

	/** A builder for a creative tab of our own, placed and paged by the loader. */
	CreativeModeTab.Builder creativeTabBuilder();

	/**
	 * Makes {@code item} compostable with the given chance of raising the composter's level. Fabric
	 * keeps a registry for it; NeoForge reads compost chances from a data map instead, so its side
	 * records each call for its data run.
	 */
	void compostable(ItemLike item, float chance);

	/** A block entity's constructor. Vanilla's own interface for it is not public. */
	@FunctionalInterface
	interface BlockEntityFactory<T extends BlockEntity> {
		T create(BlockPos pos, BlockState state);
	}
}
