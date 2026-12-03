package ch.brewevolution.cheers.client;

import ch.brewevolution.block.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

/**
 * The raised glass in first person: the player's own arm, seen from behind as from the eyes, holding
 * the drink upright in the hand. Vanilla draws a held item with no arm, so this takes over from it
 * while the arm is up (see {@link CheersAnimations#armInView}).
 */
public final class CheersFirstPerson {
	/** Where the right shoulder sits in view, in blocks from the eye: off the screen, below and right. */
	private static final float SHOULDER_X = 0.82f, SHOULDER_Y = -0.58f, SHOULDER_Z = -0.9f;
	/** How far below that the shoulder starts, so the arm comes up into view from under the screen. */
	private static final float RISE = 0.7f;
	/**
	 * The raised arm, as the model poses arms: well up past the horizontal and turned in, so the drink
	 * is at eye level, right of the crosshair.
	 */
	private static final float PITCH = -2.6f, YAW_IN = 0.3f;
	/** The arm while it is still below the screen: lower, so it swings up as it comes into view. */
	private static final float PITCH_LOW = -1.7f;
	/** The shoulder's pivot in the player model, in pixels; the arm hangs from it. */
	private static final float PIVOT_X = 5, PIVOT_Y = 2;
	/** The roll the model gives an arm drawn on its own in first person. */
	private static final float HAND_ROLL = 0.1f;

	/**
	 * How each kind of vessel sits in the fist, seen up close. From where the third-person model puts
	 * an item in the hand, square to the view: moved by {@code x, y, z} pixels (toward the middle of
	 * the screen, up, toward the eye; mirrored for the left hand), then turned {@code turn} degrees
	 * about the upright. Held as in third person, the fist would sit inside the drink.
	 */
	private enum Grip {
		/** By the handle, the mug beside the fist toward the middle, turned to show the handle. */
		MUG(5, 1, -2, 75),
		/** In the fist, the glass standing out of its top. */
		GLASS(0, 3, -1, 90),
		/** Round its body, the mouth up beside the fist and the curled tip behind it. */
		HORN(4, 1, 0, 60);

		final float x, y, z, turn;

		Grip(float x, float y, float z, float turn) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.turn = turn;
		}

		/** The grip for {@code stack}: a glass's for any drink that is neither a mug nor the horn. */
		static Grip of(ItemStack stack) {
			if (stack.is(ModBlocks.MEAD_HORN.asItem())) {
				return HORN;
			}
			if (stack.is(ModBlocks.BEER_MUG.asItem()) || stack.is(ModBlocks.KVASS_MUG.asItem())) {
				return MUG;
			}
			return GLASS;
		}
	}

	private CheersFirstPerson() {
	}

	/**
	 * Draws {@code player}'s raised {@code side} arm holding {@code stack}, {@code up} of the way into
	 * place, in the view's frame as {@code ItemInHandRenderer} starts a hand.
	 */
	public static void render(ItemInHandRenderer items, AbstractClientPlayer player, HumanoidArm side, ItemStack stack,
			float up, PoseStack pose, SubmitNodeCollector collector, int light) {
		boolean right = side == HumanoidArm.RIGHT;
		float f = right ? 1 : -1;
		Quaternionf view = pose.last().normal().getNormalizedRotation(new Quaternionf());
		pose.pushPose();
		pose.translate(f * SHOULDER_X, SHOULDER_Y - (1 - up) * RISE, SHOULDER_Z);
		// The model's frame, its back to the eye: model arms hang down +Y and the model faces -Z.
		pose.mulPose(Axis.ZP.rotation(Mth.PI));
		pose.mulPose(new Quaternionf().rotationZYX(0, -f * YAW_IN, Mth.lerp(up, PITCH_LOW, PITCH)));
		// The arm part puts itself at its pivot; it is turned about it here.
		pose.translate(f * PIVOT_X / 16, -PIVOT_Y / 16, 0);
		if (!player.isInvisible()) {
			AvatarRenderer<AbstractClientPlayer> renderer = Minecraft.getInstance().getEntityRenderDispatcher()
					.getPlayerRenderer(player);
			var skin = player.getSkin().body().texturePath();
			if (right) {
				renderer.renderRightHand(pose, collector, light, skin, player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE));
			} else {
				renderer.renderLeftHand(pose, collector, light, skin, player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE));
			}
		}
		// Into the hand as the arm part and the held-item layer put a third-person item there.
		pose.translate(-f * PIVOT_X / 16, PIVOT_Y / 16, 0);
		pose.mulPose(Axis.ZP.rotation(f * HAND_ROLL));
		pose.mulPose(Axis.XP.rotationDegrees(-90));
		pose.mulPose(Axis.YP.rotationDegrees(180));
		pose.translate(f / 16, 0.125f, -0.625f);
		// Then out of the fist, upright and square to the view, by the vessel's grip.
		Grip grip = Grip.of(stack);
		CheersAnimations.turnTo(pose, view);
		pose.translate(-f * grip.x / 16, grip.y / 16, grip.z / 16);
		pose.mulPose(Axis.YP.rotationDegrees(f * grip.turn));
		items.renderItem(player, stack, right ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
				: ItemDisplayContext.THIRD_PERSON_LEFT_HAND, pose, collector, light);
		pose.popPose();
	}
}
