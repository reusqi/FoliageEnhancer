package com.reusqi.foliageenhancer.client;

/**
 * Plain tunables for the client-side foliage scanner. Deliberately free of
 * Minecraft types.
 *
 * <p>Fields that are NOT final are user settings: {@link FoliageConfig} loads
 * them from config/foliageenhancer.properties at startup (and a later settings
 * screen will change them at runtime). Everything final is an internal tuning
 * constant. Only the client thread reads or writes these.
 */
public final class FoliageSettings {
	private FoliageSettings() {
	}

	/** Master switch for client-side wind that pushes our particles. */
	public static boolean WIND_ENABLED = true;

	/** Ticks between each particle's re-check of whether it can see the sky. */
	public static final int SHELTER_CHECK_INTERVAL_TICKS = 10;

	/** Fraction of wind still felt by a particle that cannot see the sky (0 = none). */
	public static final float SHELTERED_WIND_FACTOR = 0.15F;

	/** Maximum horizontal push per tick from wind. */
	public static final float WIND_STRENGTH = 0.04F;

	/** Ticks between wind target changes. */
	public static final int WIND_CHANGE_INTERVAL_TICKS = 400;

	/** Minimum ticks between gusts (random 500-700, ~30s average). */
	public static final int GUST_MIN_INTERVAL_TICKS = 500;

	/** Maximum ticks between gusts (random 500-700, ~30s average). */
	public static final int GUST_MAX_INTERVAL_TICKS = 700;

	/** Strength multiplier applied during a gust (2.5x breeze strength). */
	public static final float GUST_MULTIPLIER = 2.5F;

	/** Master switch for the scanner. */
	public static boolean ENABLED = true;

	/** Log the active particle count roughly every 100 ticks. */
	public static boolean DEBUG = false;

	/** Spawn spruce needle particles when enabled. */
	public static boolean SPRUCE_NEEDLES_ENABLED = true;

	/**
	 * Our Poplar leaves. When true they replace vanilla's Poplar particles
	 * (vanilla ones are hidden); when false, vanilla's Poplar particles return.
	 */
	public static boolean POPLAR_LEAVES_ENABLED = true;

	/** Chance to spawn once a valid poplar leaf block is found (P). */
	public static final float POPLAR_SPAWN_CHANCE = 0.6F;

	/** Poplar may not spawn when active count is at or above this share of the cap. */
	public static final float POPLAR_BUDGET_SHARE = 0.7F;

	/** Tint for red poplar leaves. */
	public static final int RED_POPLAR_TINT = 0xFFD43C2F;

	/** Tint for orange poplar leaves. */
	public static final int ORANGE_POPLAR_TINT = 0xFFED7D1A;

	/** Tint for yellow poplar leaves. */
	public static final int YELLOW_POPLAR_TINT = 0xFFFFC424;

	/** Ticks between scan runs (N). */
	public static final int SCAN_INTERVAL_TICKS = 2;

	/**
	 * Valid in-sphere positions sampled per run (K). Points from the bounding
	 * cube that fall outside the sphere are re-drawn instead of wasted.
	 */
	public static int SAMPLES_PER_RUN = 48;

	/** Sampling radius in blocks around the player (R). */
	public static int SCAN_RADIUS = 16;

	/**
	 * Outer scan radius for Poplar only. 32 matches vanilla's particle range
	 * (ClientLevel drops particles further than 32 blocks from the camera).
	 */
	public static int POPLAR_SCAN_RADIUS = 32;

	/**
	 * Extra Poplar-only samples per run in the shell between SCAN_RADIUS and
	 * POPLAR_SCAN_RADIUS. The shell is ~7x the inner volume, so 7 x 48 keeps
	 * the same sample density as the inner sphere.
	 */
	public static int POPLAR_OUTER_SAMPLES_PER_RUN = 336;

	/** Base samples per run at density 1.0; SAMPLES_PER_RUN = base x density. */
	public static final int BASE_SAMPLES_PER_RUN = 48;

	/** Base outer Poplar samples at density 1.0 and a 32-block range. */
	public static final int BASE_POPLAR_OUTER_SAMPLES_PER_RUN = 336;

	/** Default inner scan radius; capped by the user's particle range. */
	public static final int BASE_SCAN_RADIUS = 16;

	/** Chance to spawn once a valid spruce leaf block is found (P). */
	public static final float SPAWN_CHANCE = 0.10F;

	/** Hard cap on active particles spawned by this mod. */
	public static int PARTICLE_BUDGET = 160;

	/** Use the block/biome tint from getClientLeafTintColor instead of NEEDLE_TINT. */
	public static final boolean USE_BLOCK_TINT = false;

	/** Fixed needle colour used when USE_BLOCK_TINT is false. */
	public static final int NEEDLE_TINT = 0xFFD4A24A;

	/** Used if getClientLeafTintColor ever returns -1 for spruce leaves. */
	public static final int SPRUCE_FALLBACK_TINT = 0xFF619961;
}
