package ch.brewevolution.item;

import ch.brewevolution.component.ModComponents;
import ch.brewevolution.component.Vessel;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.InstrumentComponent;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * Mead in a goat horn. The horn holds {@link #SERVINGS} servings, and the one the barrel was given
 * comes back when the last is drunk: same sound, same name, anything else it carried. A horn that
 * never went through a barrel (the creative tab, a command) hands back a Ponder goat horn, the
 * variant a plain goat horn plays.
 *
 * <p>The servings show as a bar in the slot, drawn as vanilla draws durability, but they are not
 * durability: see {@link ModComponents#SERVINGS}. Creative players drink without spending any, as
 * they pour bottles without emptying them.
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
		return vessel(horn);
	}

	/** What is handed back after the last serving: the stored horn, or a Ponder goat horn. */
	public static ItemStack vessel(ItemStack drink) {
		Vessel vessel = drink.get(ModComponents.VESSEL);
		// A plain goat horn is a Ponder goat horn on this version: the item's own default.
		return vessel != null ? vessel.stack() : new ItemStack(Items.GOAT_HORN);
	}

	public static int servings(ItemStack drink) {
		return Mth.clamp(drink.getOrDefault(ModComponents.SERVINGS, SERVINGS), 1, SERVINGS);
	}

	/** The goat horn's own line ("Ponder"), so two mead horns can be told apart in the inventory. */
	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, display, tooltip, flag);
		ItemStack vessel = vessel(stack);
		InstrumentComponent instrument = vessel.get(DataComponents.INSTRUMENT);
		if (instrument != null) {
			instrument.addToTooltip(context, tooltip, flag, vessel);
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
