package ch.brewevolution.item;

import ch.brewevolution.component.ModComponents;
import ch.brewevolution.component.Vessel;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.Instruments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * Mead in a goat horn. The horn holds {@link #SERVINGS} servings, and the one the barrel was given
 * comes back when the last is drunk: same sound, same name, anything else it carried. A horn that
 * never went through a barrel (the creative tab, a command) hands back a Ponder goat horn.
 *
 * <p>The servings show as a bar in the slot, drawn as vanilla draws durability, but they are not
 * durability: see {@link ModComponents#SERVINGS}. Creative players drink without spending any, as
 * they pour bottles without emptying them.
 *
 * <p>On 1.21.1 a goat horn carries no instrument unless one is set, and a horn without one plays
 * nothing, so the Ponder horn handed back is given its instrument by name.
 */
public class MeadHornItem extends DrinkableBlockItem {
	public static final int SERVINGS = 2;

	public MeadHornItem(Block block, Properties settings) {
		super(block, settings.stacksTo(1).component(ModComponents.SERVINGS, SERVINGS));
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity drinker) {
		ItemStack horn = stack.copy();
		// Feeds, intoxicates and spends the item; a creative player keeps it whole.
		ItemStack left = super.finishUsingItem(stack, world, drinker);
		if (!left.isEmpty()) {
			return left;
		}
		int servings = servings(horn) - 1;
		if (servings > 0) {
			horn.set(ModComponents.SERVINGS, servings);
			return horn;
		}
		ItemStack vessel = vessel(horn, world.registryAccess());
		return vessel != null ? vessel : ItemStack.EMPTY;
	}

	/**
	 * What is handed back after the last serving: the stored horn, or a Ponder goat horn. Null only
	 * if no registries are at hand to name the instrument with.
	 */
	public static @Nullable ItemStack vessel(ItemStack drink, @Nullable HolderLookup.Provider registries) {
		Vessel vessel = drink.get(ModComponents.VESSEL);
		if (vessel != null) {
			return vessel.stack();
		}
		if (registries == null) {
			return null;
		}
		return registries.lookupOrThrow(Registries.INSTRUMENT).get(Instruments.PONDER_GOAT_HORN)
				.map(ponder -> InstrumentItem.create(Items.GOAT_HORN, ponder))
				.orElseGet(() -> new ItemStack(Items.GOAT_HORN));
	}

	public static int servings(ItemStack drink) {
		return Mth.clamp(drink.getOrDefault(ModComponents.SERVINGS, SERVINGS), 1, SERVINGS);
	}

	/**
	 * The goat horn's own line ("Ponder"), so two mead horns can be told apart in the inventory.
	 * Written as {@link InstrumentItem} writes it on this version.
	 */
	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, tooltip, flag);
		ItemStack vessel = vessel(stack, context.registries());
		Holder<Instrument> instrument = vessel != null ? vessel.get(DataComponents.INSTRUMENT) : null;
		if (instrument != null) {
			instrument.unwrapKey().ifPresent(key -> tooltip.add(
					Component.translatable(Util.makeDescriptionId("instrument", key.location()))
							.withStyle(ChatFormatting.GRAY)));
		}
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return servings(stack) < SERVINGS;
	}

	/** Vanilla's durability bar, read from the servings left. */
	@Override
	public int getBarWidth(ItemStack stack) {
		return Mth.clamp(Math.round(13.0f * servings(stack) / SERVINGS), 0, 13);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return Mth.hsvToRgb(Math.max(0.0f, (float) servings(stack) / SERVINGS) / 3.0f, 1.0f, 1.0f);
	}
}
