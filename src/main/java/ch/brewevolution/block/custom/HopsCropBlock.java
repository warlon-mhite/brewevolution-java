package ch.brewevolution.block.custom;

import ch.brewevolution.block.ModBlocks;
import net.minecraft.item.ItemConvertible;

/**
 * Hops. Eight growth stages, exactly as before — but as eight states of one block instead of eight
 * registered blocks each carrying its own block entity. Extending {@link net.minecraft.block.CropBlock}
 * also hands us bone meal, trampling, farmland checks and the {@code #minecraft:crops} behaviour for
 * free, all of which the legacy version reimplemented by hand in tick procedures.
 */
public class HopsCropBlock extends net.minecraft.block.CropBlock {
	public HopsCropBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected ItemConvertible getSeedsItem() {
		return ModBlocks.HOPS_SEEDS;
	}
}
