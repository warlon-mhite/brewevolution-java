package ch.brewevolution.block.entity;

import ch.brewevolution.component.ModComponents;
import ch.brewevolution.component.Vessel;
import ch.brewevolution.item.MeadHornItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
	protected void applyImplicitComponents(DataComponentGetter components) {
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
	public void removeComponentsFromTag(ValueOutput view) {
		super.removeComponentsFromTag(view);
		view.discard(VESSEL);
		view.discard(SERVINGS);
	}

	@Override
	protected void saveAdditional(ValueOutput view) {
		super.saveAdditional(view);
		view.storeNullable(VESSEL, Vessel.CODEC, vessel);
		view.putInt(SERVINGS, servings);
	}

	@Override
	protected void loadAdditional(ValueInput view) {
		super.loadAdditional(view);
		vessel = view.read(VESSEL, Vessel.CODEC).orElse(null);
		servings = view.getIntOr(SERVINGS, MeadHornItem.SERVINGS);
	}
}
