package ch.brewevolution.render;

/**
 * The full mug's idle loop, keyframe for keyframe as it was drawn for the mod in Blockbench (8.36 s):
 * the surface rises half a pixel and settles, one lump of foam swells slightly and sways, the other
 * sinks into the drink and comes back up, and a little after the middle a drop runs down the side.
 * Times are in seconds into the loop, offsets in model pixels (y up).
 */
public final class DrinkSurfaceAnimation {
	/** One loop, in seconds. */
	public static final float LENGTH = 8.36f;
	/** Five loops are a whole number of ticks (836), so the clock can wrap without a jump. */
	public static final long TICKS_PER_FIVE_LOOPS = 836L;

	private static final float SURFACE_TOP = 4.2f;
	private static final float HEAD_LOW = 4.16f;
	private static final float DRIP_STARTS = 5.72f;
	private static final float DRIP_LANDS = 5.96f;
	private static final float DRIP_GONE = 6.16f;

	private DrinkSurfaceAnimation() {
	}

	/** Seconds into the loop for a clock in ticks. */
	public static float seconds(long gameTime, float partialTick) {
		return (Math.floorMod(gameTime, TICKS_PER_FIVE_LOOPS) + partialTick) / 20f % LENGTH;
	}

	/** The drink's surface: up half a pixel and back down, linearly. */
	public static float surfaceRise(float t) {
		return t < SURFACE_TOP ? lerp(t / SURFACE_TOP, 0f, 0.5f) : lerp((t - SURFACE_TOP) / (LENGTH - SURFACE_TOP), 0.5f, 0f);
	}

	/** The raised lump of foam drifts a tenth of a pixel sideways, easing in, and back. */
	public static float lumpSway(float t) {
		return t < SURFACE_TOP
				? 0.1f * easeInQuad(t / SURFACE_TOP)
				: lerp((t - SURFACE_TOP) / (LENGTH - SURFACE_TOP), 0.1f, 0f);
	}

	/** ...and swells by a twentieth while it does. */
	public static float lumpScale(float t) {
		return t < SURFACE_TOP
				? lerp(t / SURFACE_TOP, 1f, 1.05f)
				: lerp((t - SURFACE_TOP) / (LENGTH - SURFACE_TOP), 1.05f, 1f);
	}

	/** The raised lump sits half a pixel lower than modelled, all along. */
	public static final float LUMP_DROP = -0.5f;

	/** The other lump of foam sinks half a pixel and comes back up. */
	public static float headRise(float t) {
		return t < HEAD_LOW ? lerp(t / HEAD_LOW, 0.8f, 0.3f) : lerp((t - HEAD_LOW) / (LENGTH - HEAD_LOW), 0.3f, 0.8f);
	}

	/**
	 * The drop is only drawn while it runs and fades. Before that it rests inside the rim, face to
	 * face with it, where it would only flicker; after it, it has shrunk to nothing.
	 */
	public static boolean dripShows(float t) {
		return t > DRIP_STARTS && t < DRIP_GONE;
	}

	/** Five pixels down the side, gathering speed (ease-in circular). */
	public static float dripFall(float t) {
		if (t <= DRIP_STARTS) {
			return 0f;
		}
		return t < DRIP_LANDS ? -5f * easeInCirc((t - DRIP_STARTS) / (DRIP_LANDS - DRIP_STARTS)) : -5f;
	}

	/** Then shrinks away once it has landed. */
	public static float dripScale(float t) {
		if (t < DRIP_LANDS) {
			return 1f;
		}
		return t < DRIP_GONE ? lerp((t - DRIP_LANDS) / (DRIP_GONE - DRIP_LANDS), 1f, 0f) : 0f;
	}

	private static float lerp(float delta, float from, float to) {
		return from + (to - from) * delta;
	}

	private static float easeInQuad(float x) {
		return x * x;
	}

	private static float easeInCirc(float x) {
		return 1f - (float) Math.sqrt(1f - x * x);
	}
}
