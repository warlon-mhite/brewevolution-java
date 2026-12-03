package ch.brewevolution.mixin.client;

import ch.brewevolution.cheers.client.CheersRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** A player's render state carries its cheers ({@link CheersRenderState}). */
@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements CheersRenderState {
	@Unique
	private float brewevolution$cheersLift;
	@Unique
	private @Nullable HumanoidArm brewevolution$cheersArm;

	@Override
	public float brewevolution$cheersLift() {
		return brewevolution$cheersLift;
	}

	@Override
	public @Nullable HumanoidArm brewevolution$cheersArm() {
		return brewevolution$cheersArm;
	}

	@Override
	public void brewevolution$setCheers(float lift, @Nullable HumanoidArm arm) {
		brewevolution$cheersLift = lift;
		brewevolution$cheersArm = arm;
	}
}
