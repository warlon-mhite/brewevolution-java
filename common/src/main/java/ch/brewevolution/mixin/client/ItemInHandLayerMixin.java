package ch.brewevolution.mixin.client;

import ch.brewevolution.cheers.client.CheersAnimations;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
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

	@Inject(method = "renderArmWithItem", at = @At("HEAD"))
	private void brewevolution$readUp(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
			HumanoidArm arm, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
		if (brewevolution$lift(entity, arm) > 0) {
			brewevolution$bodyUp = CheersAnimations.direction(pose, brewevolution$MODEL_UP);
		}
	}

	@Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
	private void brewevolution$keepUpright(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
			HumanoidArm arm, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
		float lift = brewevolution$lift(entity, arm);
		if (lift > 0) {
			CheersAnimations.turnUp(pose, brewevolution$bodyUp, lift);
		}
	}

	@Unique
	private static float brewevolution$lift(LivingEntity entity, HumanoidArm arm) {
		return entity instanceof Player player && CheersAnimations.arm(player) == arm
				? CheersAnimations.lift(player, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true))
				: 0;
	}
}
