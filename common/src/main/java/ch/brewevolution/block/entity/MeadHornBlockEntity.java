package ch.brewevolution.block.entity;

import ch.brewevolution.component.ModComponents;
import ch.brewevolution.component.Vessel;
import ch.brewevolution.item.MeadHornItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A mead horn set down on a table keeps the goat horn it was brewed in and the servings left in it,
 * so picking it up or breaking it hands back the same drink. Vanilla's decorated pot keeps its
 * sherds the same way: components in from the item on placement, out to the item on the way back.
 */
public class MeadHornBlockEntity extends BlockEntity {
	private static final String VESSEL = "vessel";
	private static final String SERVINGS = "servings";

	private @Nullable Vessel vessel;
	private int servings = MeadHornItem.SERVINGS;

	public MeadHornBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.MEAD_HORN, pos, state);
	}

	@Override
	protected void applyImplicitComponents(DataComponentInput components) {
		super.applyImplicitComponents(components);
		vessel = components.get(ModComponents.VESSEL);
		servings = components.getOrDefault(ModComponents.SERVINGS, MeadHornItem.SERVINGS);
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		if (vessel != null) {
			components.set(ModComponents.VESSEL, vessel);
		}
		components.set(ModComponents.SERVINGS, servings);
	}

	/** The two are carried as components on the item; its block entity data need not repeat them. */
	@Override
	public void removeComponentsFromTag(CompoundTag nbt) {
		super.removeComponentsFromTag(nbt);
		nbt.remove(VESSEL);
		nbt.remove(SERVINGS);
	}

	@Override
	protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.saveAdditional(nbt, registries);
		if (vessel != null) {
			Vessel.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), vessel)
					.ifSuccess(tag -> nbt.put(VESSEL, tag));
		}
		nbt.putInt(SERVINGS, servings);
	}

	@Override
	protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.loadAdditional(nbt, registries);
		vessel = nbt.contains(VESSEL, Tag.TAG_COMPOUND)
				? Vessel.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), nbt.get(VESSEL))
						.result().orElse(null)
				: null;
		servings = nbt.contains(SERVINGS, Tag.TAG_INT) ? nbt.getInt(SERVINGS) : MeadHornItem.SERVINGS;
	}
}
