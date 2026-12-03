package ch.brewevolution.mixin.client;

import ch.brewevolution.cheers.client.CheersAnimations;
import ch.brewevolution.cheers.client.CheersFirstPerson;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * First person: the hand raising a glass. The drink goes down out of view as vanilla lowers an item it
 * swaps out, the player's arm comes up holding it in its place, and the drink comes back at the end.
 */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
	@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
	private void brewevolution$raisedArm(AbstractClientPlayer player, float partialTick, float pitch,
			InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack pose,
			SubmitNodeCollector collector, int light, CallbackInfo ci) {
		float t = brewevolution$raising(player, hand, partialTick);
		if (CheersAnimations.armInView(t) && !player.isScoping()) {
			CheersFirstPerson.render((ItemInHandRenderer) (Object) this, player, CheersAnimations.arm(player), stack,
					CheersAnimations.armUp(t), pose, collector, light);
			ci.cancel();
		}
	}

	/** Right after the method pushes its own pose, so its own pop puts the drink back. */
	@Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER))
	private void brewevolution$lowerDrink(AbstractClientPlayer player, float partialTick, float pitch,
			InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack pose,
			SubmitNodeCollector collector, int light, CallbackInfo ci) {
		float t = brewevolution$raising(player, hand, partialTick);
		if (t >= 0) {
			pose.translate(0, -0.6f * CheersAnimations.lowered(t), 0);
		}
	}

	/** Ticks into the gesture when {@code hand} is the one raising a glass, else negative. */
	@Unique
	private static float brewevolution$raising(AbstractClientPlayer player, InteractionHand hand, float partialTick) {
		HumanoidArm side = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		return side == CheersAnimations.arm(player) ? CheersAnimations.elapsed(player, partialTick) : -1;
	}
}
