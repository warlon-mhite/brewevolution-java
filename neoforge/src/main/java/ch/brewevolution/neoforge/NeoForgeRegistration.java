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
 * <p>Compost chances are data on NeoForge, read from the mod's datapack (a data map), so here they are
 * only written down: the data run turns them into that file ({@code NeoForgeData}), and the file is
 * committed.
 */
public final class NeoForgeRegistration implements Registration {
	private final Map<ItemLike, Float> compostables = new LinkedHashMap<>();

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

	/** Every compost chance asked for, in the order the mod asked: what the data run writes. */
	public Map<ItemLike, Float> compostables() {
		return Collections.unmodifiableMap(compostables);
	}
}
