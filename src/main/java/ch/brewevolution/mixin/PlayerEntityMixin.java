package ch.brewevolution.mixin;

import ch.brewevolution.effect.Intoxication;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.player.PlayerEntity;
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
 * <p><b>Check this first on every Minecraft version bump.</b> The whole drunkenness system hangs on
 * this one injection and the target has already moved once inside the 1.21 line: the {@code main}
 * branch (1.21.11) hooks {@code ConsumableComponent.finishConsumption} instead, because the
 * consumable component did not exist before 1.21.2. {@code defaultRequire: 1} turns a miss into a
 * crash on world load rather than a mod that looks fine and never gets anyone drunk, which is the
 * right way round — and {@code fabric.mod.json} pins Minecraft to a single version so a bump has to
 * be deliberate.
 *
 * <p>The target is the <b>player's</b> {@code eatFood}, at {@code HEAD}: it feeds the hunger bar and
 * only then calls up to {@code LivingEntity.eatFood}, so a hook on the living entity reads a stomach
 * the drink has already filled. The empty-stomach rule needs the hunger before the drink's own
 * {@code FoodComponent} lands; moving the injection would silently weaken it. Only players get
 * drunk, so nothing else needs the hook.
 */
@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {
	@Inject(method = "eatFood", at = @At("HEAD"))
	private void brewevolution$intoxicate(World world, ItemStack stack, FoodComponent food,
			CallbackInfoReturnable<ItemStack> cir) {
		if (Intoxication.isAlcoholic(stack)) {
			Intoxication.drink(world, (PlayerEntity) (Object) this, stack);
		}
	}
}
