package ch.brewevolution.mixin.client;

import ch.brewevolution.cheers.client.CheersAnimations;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Raises the arm holding the drink once the model has posed it. At the end of
 * {@code HumanoidModel.setupAnim}: {@code PlayerModel.setupAnim} calls this first and copies the arms
 * to the sleeves after, so the sleeves follow. Vanilla's arm poses are an enum no mod can add to, hence
 * an override rather than a pose of our own. Armour copies its pose from this model, so it rises too.
 */
@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
	@Shadow
	@Final
	public ModelPart rightArm;
	@Shadow
	@Final
	public ModelPart leftArm;

	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void brewevolution$raiseGlass(LivingEntity entity, float limbSwing, float limbSwingAmount,
			float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
		// The model is given the age with the frame's partial tick in it, not the partial tick itself. An
		// age that holds none is a pose set up for something else: the first-person hand is posed with 0.
		float partialTick = entity instanceof Player ? ageInTicks - entity.tickCount : -1;
		if (entity instanceof Player player && partialTick >= 0 && partialTick <= 1) {
			float lift = CheersAnimations.lift(player, partialTick);
			HumanoidArm side = CheersAnimations.arm(player);
			if (lift > 0 && side != null) {
				CheersAnimations.poseArm(side == HumanoidArm.RIGHT ? rightArm : leftArm, side, lift);
			}
		}
	}
}
