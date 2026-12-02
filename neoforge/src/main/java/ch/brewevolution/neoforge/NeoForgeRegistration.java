package ch.brewevolution.neoforge;

import ch.brewevolution.platform.Registration;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * NeoForge takes the mod's content in its registry events ({@code BrewevolutionNeoForge}); what is
 * left here is what it keeps in a place of its own.
 *
 * <p>Compost chances, and which copper block ages or waxes into which, are data on NeoForge, read from
 * the mod's datapack (data maps), so here they are only written down: the data run turns them into
 * those files ({@code NeoForgeData}), and the files are committed.
 */
public final class NeoForgeRegistration implements Registration {
	private final Map<ItemLike, Float> compostables = new LinkedHashMap<>();
	private final Map<Block, Block> weathering = new LinkedHashMap<>();
	private final Map<Block, Block> waxing = new LinkedHashMap<>();

	@Override
	public <T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityFactory<? extends T> factory, Block... blocks) {
		// 1.21.1 still opens vanilla's builder; a block entity type needs no data-fixer type.
		return BlockEntityType.Builder.<T>of(factory::create, blocks).build(null);
	}

	@Override
	public CreativeModeTab.Builder creativeTabBuilder() {
		return CreativeModeTab.builder();
	}

	@Override
	public void compostable(ItemLike item, float chance) {
		compostables.put(item, chance);
	}

	@Override
	public void weathersInto(Block block, Block next) {
		weathering.put(block, next);
	}

	@Override
	public void waxesInto(Block block, Block waxed) {
		waxing.put(block, waxed);
	}

	/** Every compost chance asked for, in the order the mod asked: what the data run writes. */
	public Map<ItemLike, Float> compostables() {
		return Collections.unmodifiableMap(compostables);
	}

	/** Each copper block and the stage it oxidises into, for the data run. */
	public Map<Block, Block> weathering() {
		return Collections.unmodifiableMap(weathering);
	}

	/** Each copper block and its waxed twin, for the data run. */
	public Map<Block, Block> waxing() {
		return Collections.unmodifiableMap(waxing);
	}
}
