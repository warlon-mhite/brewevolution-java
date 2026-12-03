package ch.brewevolution.cheers.client;

import ch.brewevolution.cheers.Cheers;
import ch.brewevolution.cheers.CheersGesture;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Who is raising a glass on this client, and how far it is up. Timed on the level's game time, so a
 * frozen or slowed game freezes or slows the gesture with everything else.
 */
public final class CheersAnimations {
	/** Ticks to raise the drink, and the tick it starts coming down; it is down at {@link Cheers#LENGTH}. */
	static final float RAISED_AT = 6, LOWERED_FROM = 20;
	/**
	 * The raised arm in third person: reaching forward and a quarter of the way up from the horizontal,
	 * turned a little in, so the drink is held out in front of the shoulder at eye height, as a toast.
	 */
	static final float ARM_PITCH = -2.0f, ARM_YAW_IN = 0.2f;
	/**
	 * First person: ticks the drink takes to go out of view at the start, the arm holding it then
	 * coming up in its place, and to come back at the end, as vanilla swaps one held item for another.
	 */
	static final float SWAP = 2;

	private record Raise(long start, InteractionHand hand) {
	}

	private static final Int2ObjectMap<Raise> RAISING = new Int2ObjectOpenHashMap<>();
	/** The level the entity ids in {@link #RAISING} belong to. */
	private static @Nullable Level level;

	private CheersAnimations() {
	}

	/** The server says this player raises a glass: from now, replacing one already up. */
	static void start(CheersGesture gesture) {
		Level current = Minecraft.getInstance().level;
		if (current == null) {
			return;
		}
		follow(current);
		RAISING.put(gesture.entityId(), new Raise(current.getGameTime(), gesture.hand()));
	}

	/** Each client tick: forgets finished gestures, and everything on a change of level. */
	static void tick(Minecraft minecraft) {
		follow(minecraft.level);
		if (level != null) {
			long now = level.getGameTime();
			RAISING.values().removeIf(raise -> now < raise.start() || now - raise.start() >= Cheers.LENGTH);
		}
	}

	private static void follow(@Nullable Level current) {
		if (current != level) {
			RAISING.clear();
			level = current;
		}
	}

	public static boolean isRaising(int entityId) {
		return RAISING.containsKey(entityId);
	}

	/** Ticks since {@code player} began raising a glass, at this frame; negative when none is raised. */
	public static float elapsed(Player player, float partialTick) {
		Raise raise = RAISING.get(player.getId());
		if (raise == null || player.level() != level || !Cheers.armsFree(player)) {
			return -1;
		}
		// A frozen game stops its clock but not the frame's partial tick: hold still instead.
		float partial = player.level().tickRateManager().runsNormally() ? partialTick : 0;
		float t = player.level().getGameTime() - raise.start() + partial;
		return t < Cheers.LENGTH ? t : -1;
	}

	/** How far {@code player}'s glass is up, 0 (down) to 1 (raised), at this frame. */
	public static float lift(Player player, float partialTick) {
		return curve(elapsed(player, partialTick));
	}

	/** The arm that raises {@code player}'s glass, or null when none is raised. */
	public static @Nullable HumanoidArm arm(Player player) {
		Raise raise = RAISING.get(player.getId());
		if (raise == null) {
			return null;
		}
		return raise.hand() == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
	}

	/** Up quickly and easing in, held, then down smoothly. */
	static float curve(float t) {
		if (t < 0 || t >= Cheers.LENGTH) {
			return 0;
		}
		if (t < RAISED_AT) {
			return easeOut(t / RAISED_AT);
		}
		if (t < LOWERED_FROM) {
			return 1;
		}
		return 1 - smooth((t - LOWERED_FROM) / (Cheers.LENGTH - LOWERED_FROM));
	}

	/** First person: whether the raised arm is drawn {@code t} ticks into the gesture, in place of the drink. */
	public static boolean armInView(float t) {
		return t >= SWAP && t < Cheers.LENGTH - SWAP;
	}

	/**
	 * First person, outside {@link #armInView}: how far the drink as vanilla draws it is lowered out of
	 * view, 0 (in place) to 1 (gone), like vanilla's own equip animation.
	 */
	public static float lowered(float t) {
		if (t < 0) {
			return 0;
		}
		return Mth.clamp(Math.min(t, Cheers.LENGTH - t) / SWAP, 0, 1);
	}

	/**
	 * First person, while {@link #armInView}: how far the arm is up, 0 (below the screen) to 1 (raised).
	 * It comes up just after the third-person arm and goes back down in time for the drink to return.
	 */
	public static float armUp(float t) {
		float top = RAISED_AT + 1, gone = Cheers.LENGTH - SWAP;
		if (t < SWAP || t >= gone) {
			return 0;
		}
		if (t < top) {
			return easeOut((t - SWAP) / (top - SWAP));
		}
		if (t < LOWERED_FROM) {
			return 1;
		}
		return 1 - smooth((t - LOWERED_FROM) / (gone - LOWERED_FROM));
	}

	private static float easeOut(float x) {
		return 1 - (1 - x) * (1 - x);
	}

	private static float smooth(float x) {
		return x * x * (3 - 2 * x);
	}

	/**
	 * The third-person arm, after the model has posed it: carried from wherever it was (walking,
	 * sneaking, riding) to the raised pose by {@code lift}. The drink follows the hand by itself.
	 */
	public static void poseArm(ModelPart arm, HumanoidArm side, float lift) {
		float in = side == HumanoidArm.RIGHT ? -ARM_YAW_IN : ARM_YAW_IN;
		arm.xRot = Mth.lerp(lift, arm.xRot, ARM_PITCH);
		arm.yRot = Mth.lerp(lift, arm.yRot, in);
		arm.zRot = Mth.lerp(lift, arm.zRot, 0);
	}

	/** Where {@code local}, a direction in the pose's current frame, points in the frame the stack started from. */
	public static Vector3f direction(PoseStack pose, Vector3fc local) {
		return pose.last().normal().transform(new Vector3f(local)).normalize();
	}

	/** Turns the frame about its origin to {@code wanted}, an orientation in the frame the pose stack started from. */
	public static void turnTo(PoseStack pose, Quaternionfc wanted) {
		Quaternionf frame = pose.last().normal().getNormalizedRotation(new Quaternionf());
		pose.mulPose(frame.conjugate().mul(wanted));
	}

	/**
	 * Turns the frame about its origin by {@code amount} of the way to stand its +Y along {@code up},
	 * given in the frame the pose stack started from. A held item turns with the arm, so a raised arm
	 * would tip the drink over; held items' display transforms turn only about Y, so this stands any
	 * drink upright in the hand.
	 */
	public static void turnUp(PoseStack pose, Vector3fc up, float amount) {
		Quaternionf frame = pose.last().normal().getNormalizedRotation(new Quaternionf());
		Vector3f current = frame.transform(new Vector3f(0, 1, 0));
		Quaternionf turn = new Quaternionf().rotationTo(current, up);
		Quaternionf local = new Quaternionf(frame).conjugate().mul(turn).mul(frame);
		pose.mulPose(new Quaternionf().slerp(local, amount));
	}
}
