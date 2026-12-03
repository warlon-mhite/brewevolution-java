package ch.brewevolution.mixin.client;

import ch.brewevolution.cheers.client.CheersAnimations;
import ch.brewevolution.cheers.client.CheersRenderState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Raises the arm holding the drink once the model has posed it. At the end of
 * {@code HumanoidModel.setupAnim}, the last word on a player's arms: {@code PlayerModel.setupAnim} does
 * its own work first and then calls this, and the sleeves are the arms' children. Vanilla's arm
 * poses are an enum no mod can add to, hence an override rather than a pose of our own. Armour
 * models are posed from the same render state, so the armour's arm rises with it.
 */
@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
	@Shadow
	@Final
	public ModelPart rightArm;
	@Shadow
	@Final
	public ModelPart leftArm;

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
	private void brewevolution$raiseGlass(HumanoidRenderState state, CallbackInfo ci) {
		if ((Object) state instanceof CheersRenderState cheers && cheers.brewevolution$cheersLift() > 0) {
			HumanoidArm side = cheers.brewevolution$cheersArm();
			if (side != null) {
				CheersAnimations.poseArm(side == HumanoidArm.RIGHT ? rightArm : leftArm, side,
						cheers.brewevolution$cheersLift());
			}
		}
	}
}
