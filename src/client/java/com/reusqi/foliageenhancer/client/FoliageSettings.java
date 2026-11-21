package com.reusqi.foliageenhancer.client;

/**
 * Plain tunables for the client-side foliage scanner. Deliberately free of
 * Minecraft types, with no config screen and no file I/O yet.
 */
public final class FoliageSettings {
	private FoliageSettings() {
	}

	/** Master switch for client-side wind that pushes our particles. */
	public static final boolean WIND_ENABLED = true;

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
	public static final boolean ENABLED = true;

	/** Log the active particle count roughly every 100 ticks. */
	public static final boolean DEBUG = true;

	/** Spawn spruce needle particles when enabled. */
	public static final boolean SPRUCE_NEEDLES_ENABLED = true;

	/** Spawn poplar leaf particles when enabled. */
	public static final boolean POPLAR_LEAVES_ENABLED = true;

	/** Replace vanilla Poplar falling-leaf particles with our POPLAR_LEAF particles. */
	public static final boolean REPLACE_VANILLA_POPLAR_PARTICLES = true;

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

	/** Random positions sampled per run (K). */
	public static final int SAMPLES_PER_RUN = 48;

	/** Sampling radius in blocks around the player (R). */
	public static final int SCAN_RADIUS = 16;

	/** Chance to spawn once a valid spruce leaf block is found (P). */
	public static final float SPAWN_CHANCE = 0.10F;

	/** Hard cap on active particles spawned by this mod. */
	public static final int PARTICLE_BUDGET = 160;

	/** Use the block/biome tint from getClientLeafTintColor instead of NEEDLE_TINT. */
	public static final boolean USE_BLOCK_TINT = false;

	/** Fixed needle colour used when USE_BLOCK_TINT is false. */
	public static final int NEEDLE_TINT = 0xFFD4A24A;

	/** Used if getClientLeafTintColor ever returns -1 for spruce leaves. */
	public static final int SPRUCE_FALLBACK_TINT = 0xFF619961;
}
