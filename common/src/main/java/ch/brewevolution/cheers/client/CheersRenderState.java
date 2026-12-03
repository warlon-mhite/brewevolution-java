package ch.brewevolution.cheers.client;

import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.Nullable;

/**
 * What a player's render state carries of a cheers: how far the glass is up and which arm holds it,
 * copied from the player when the frame's state is made, read when the model is posed. Added to
 * vanilla's player render state by a mixin.
 */
public interface CheersRenderState {
	float brewevolution$cheersLift();

	@Nullable HumanoidArm brewevolution$cheersArm();

	void brewevolution$setCheers(float lift, @Nullable HumanoidArm arm);
}
