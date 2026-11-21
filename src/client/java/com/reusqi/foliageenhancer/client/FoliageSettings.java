package com.reusqi.foliageenhancer.client;

/**
 * Plain tunables for the client-side foliage scanner. Deliberately free of
 * Minecraft types, with no config screen and no file I/O yet.
 */
public final class FoliageSettings {
	private FoliageSettings() {
	}

	/** Master switch for the scanner. */
	public static final boolean ENABLED = true;

	/** Log the active particle count roughly every 100 ticks. */
	public static final boolean DEBUG = false;

	/** Ticks between scan runs (N). */
	public static final int SCAN_INTERVAL_TICKS = 2;

	/** Random positions sampled per run (K). */
	public static final int SAMPLES_PER_RUN = 48;

	/** Sampling radius in blocks around the player (R). */
	public static final int SCAN_RADIUS = 16;

	/** Chance to spawn once a valid spruce leaf block is found (P). */
	public static final float SPAWN_CHANCE = 0.10F;

	/** Hard cap on active particles spawned by this mod. */
	public static final int PARTICLE_BUDGET = 120;

	/** Use the block/biome tint from getClientLeafTintColor instead of NEEDLE_TINT. */
	public static final boolean USE_BLOCK_TINT = false;

	/** Fixed needle colour used when USE_BLOCK_TINT is false. */
	public static final int NEEDLE_TINT = 0xFFD4A24A;

	/** Used if getClientLeafTintColor ever returns -1 for spruce leaves. */
	public static final int SPRUCE_FALLBACK_TINT = 0xFF619961;
}
