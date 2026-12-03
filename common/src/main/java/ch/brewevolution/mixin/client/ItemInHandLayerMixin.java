package ch.brewevolution.mixin.client;

import ch.brewevolution.cheers.client.CheersAnimations;
import ch.brewevolution.cheers.client.CheersRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps a raised drink upright. A held item turns with the arm, so a raised arm would tip the mug; the
 * body's up is read as the layer starts, in the model's frame, and once the item is in the hand it is
 * turned about the hand to stand along it, by as much as the arm is raised.
 */
@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin {
	/** The model's up, -Y in its own frame. */
	@Unique
	private static final Vector3f brewevolution$MODEL_UP = new Vector3f(0, -1, 0);
	@Unique
	private Vector3f brewevolution$bodyUp = brewevolution$MODEL_UP;

	@Inject(method = "submitArmWithItem", at = @At("HEAD"))
	private void brewevolution$readUp(ArmedEntityRenderState state, ItemStackRenderState item, ItemStack stack,
			HumanoidArm arm, PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
		if (brewevolution$lift(state, arm) > 0) {
			brewevolution$bodyUp = CheersAnimations.direction(pose, brewevolution$MODEL_UP);
		}
	}

	@Inject(method = "submitArmWithItem", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
	private void brewevolution$keepUpright(ArmedEntityRenderState state, ItemStackRenderState item, ItemStack stack,
			HumanoidArm arm, PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
		float lift = brewevolution$lift(state, arm);
		if (lift > 0) {
			CheersAnimations.turnUp(pose, brewevolution$bodyUp, lift);
		}
	}

	@Unique
	private static float brewevolution$lift(ArmedEntityRenderState state, HumanoidArm arm) {
		return (Object) state instanceof CheersRenderState cheers && cheers.brewevolution$cheersArm() == arm
				? cheers.brewevolution$cheersLift() : 0;
	}
}
