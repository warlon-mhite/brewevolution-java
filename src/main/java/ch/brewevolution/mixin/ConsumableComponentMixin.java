package ch.brewevolution.mixin;

import ch.brewevolution.effect.Intoxication;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The one hook the whole drinking system hangs on.
 *
 * <p>{@code finishConsumption} is the single point every completed eat/drink passes through, ours
 * and every other mod's. Checking the tag here means a third-party mod makes its own beverage
 * intoxicating by shipping one JSON file — {@code data/brewevolution/tags/item/alcoholic_drinks.json}
 * — with no compile-time dependency on us. Fabric API has no event for this, which is the bar the
 * cookbook sets for reaching for a mixin.
 *
 * <p><b>Check this first on every Minecraft version bump.</b> The whole drunkenness system hangs on
 * this one injection and the target has already moved once inside the 1.21 line: the {@code 1.21.1}
 * branch hooks {@code LivingEntity.eatFood} instead, because {@code ConsumableComponent} did not
 * exist before 1.21.2. {@code defaultRequire: 1} turns a miss into a crash on world load rather
 * than a mod that looks fine and never gets anyone drunk, which is the right way round — and
 * {@code fabric.mod.json} pins Minecraft to a single version so a bump has to be deliberate.
 *
 * <p>The injection is at {@code HEAD} on purpose: the hunger reading the empty-stomach rule needs
 * is taken before this method applies the drink's own {@code FoodComponent}. Moving it would
 * silently invert the mechanic.
 */
@Mixin(ConsumableComponent.class)
public class ConsumableComponentMixin {
	@Inject(method = "finishConsumption", at = @At("HEAD"))
	private void brewevolution$intoxicate(World world, LivingEntity entity, ItemStack stack,
			CallbackInfoReturnable<ItemStack> cir) {
		if (Intoxication.isAlcoholic(stack)) {
			Intoxication.drink(world, entity, stack);
		}
	}
}
