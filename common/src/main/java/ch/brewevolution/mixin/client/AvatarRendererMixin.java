package ch.brewevolution.mixin.client;

import ch.brewevolution.cheers.client.CheersAnimations;
import ch.brewevolution.cheers.client.CheersRenderState;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Copies a player's cheers into the frame's render state, where the model reads its pose from.
 * Render states are reused from frame to frame, so a player not raising a glass is written 0.
 */
@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
			at = @At("TAIL"))
	private void brewevolution$extractCheers(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
		CheersRenderState cheers = (CheersRenderState) state;
		float lift = entity instanceof Player player ? CheersAnimations.lift(player, partialTick) : 0;
		cheers.brewevolution$setCheers(lift, lift > 0 ? CheersAnimations.arm((Player) entity) : null);
	}
}
