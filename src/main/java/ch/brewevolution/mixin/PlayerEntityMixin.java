package ch.brewevolution.mixin;

import ch.brewevolution.effect.Intoxication;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The one hook the whole drinking system hangs on.
 *
 * <p>{@code eat} is the single point every completed eat/drink passes through on 1.21.1, ours
 * and every other mod's. Checking the tag here means a third-party mod makes its own beverage
 * intoxicating by shipping one JSON file — {@code data/brewevolution/tags/item/alcoholic_drinks.json}
 * — with no compile-time dependency on us. Fabric API has no event for this, which is the bar the
 * cookbook sets for reaching for a mixin.
 *
 * <p><b>Check this first on every Minecraft version bump.</b> The whole drunkenness system hangs on
 * this one injection and the target has already moved once inside the 1.21 line: the {@code main}
 * branch (1.21.11) hooks {@code Consumable.onConsume} instead, because the
 * consumable component did not exist before 1.21.2. {@code defaultRequire: 1} turns a miss into a
 * crash on world load rather than a mod that looks fine and never gets anyone drunk, which is the
 * right way round — and {@code fabric.mod.json} pins Minecraft to a single version so a bump has to
 * be deliberate.
 *
 * <p>The target is the <b>player's</b> {@code eat}, at {@code HEAD}: it feeds the hunger bar and
 * only then calls up to {@code LivingEntity.eat}, so a hook on the living entity reads a stomach
 * the drink has already filled. The empty-stomach rule needs the hunger before the drink's own
 * {@code FoodProperties} land; moving the injection would silently weaken it. Only players get
 * drunk, so nothing else needs the hook.
 */
@Mixin(Player.class)
public class PlayerEntityMixin {
	@Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"))
	private void brewevolution$intoxicate(Level world, ItemStack stack, FoodProperties food,
			CallbackInfoReturnable<ItemStack> cir) {
		if (Intoxication.isAlcoholic(stack)) {
			Intoxication.drink(world, (Player) (Object) this, stack);
		}
	}
}
