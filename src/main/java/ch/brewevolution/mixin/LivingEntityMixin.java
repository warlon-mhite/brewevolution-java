package ch.brewevolution.mixin;

import ch.brewevolution.effect.Intoxication;
import net.minecraft.component.type.FoodComponent;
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
 * <p>{@code eatFood} is the single point every completed eat/drink passes through on 1.21.1, ours
 * and every other mod's. Checking the tag here means a third-party mod makes its own beverage
 * intoxicating by shipping one JSON file — {@code data/brewevolution/tags/item/alcoholic_drinks.json}
 * — with no compile-time dependency on us. Fabric API has no event for this, which is the bar the
 * cookbook sets for reaching for a mixin.
 *
 * <p>The 1.21.11 branch injects into {@code ConsumableComponent.finishConsumption} instead; the
 * consumable component did not exist until 1.21.2.
 */
@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	@Inject(method = "eatFood", at = @At("HEAD"))
	private void brewevolution$intoxicate(World world, ItemStack stack, FoodComponent food,
			CallbackInfoReturnable<ItemStack> cir) {
		if (Intoxication.isAlcoholic(stack)) {
			Intoxication.drink(world, (LivingEntity) (Object) this, stack);
		}
	}
}
