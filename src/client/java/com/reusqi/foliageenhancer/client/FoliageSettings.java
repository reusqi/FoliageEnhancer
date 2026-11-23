package com.reusqi.foliageenhancer.client;

/**
 * Particle and wind tunables. Non-final fields are set from the config by
 * {@link FoliageConfig}; final fields are fixed.
 */
public final class FoliageSettings {
	private FoliageSettings() {
	}

	// Toggles
	public static boolean ENABLED = true;
	public static boolean WIND_ENABLED = true;
	public static boolean SPRUCE_NEEDLES_ENABLED = true;
	public static boolean POPLAR_LEAVES_ENABLED = true;
	public static boolean OAK_LEAVES_ENABLED = true;
	public static boolean BIRCH_LEAVES_ENABLED = true;
	public static boolean DARK_OAK_LEAVES_ENABLED = true;
	public static boolean CHERRY_PETALS_ENABLED = true;
	public static boolean PALE_OAK_LEAVES_ENABLED = true;
	public static boolean POLLEN_ENABLED = true;

	// Scanning
	public static final int SCAN_INTERVAL_TICKS = 2;
	public static final int BASE_SCAN_RADIUS = 16;
	public static final int BASE_SAMPLES_PER_RUN = 48;
	public static final int BASE_OUTER_SAMPLES_PER_RUN = 336;
	public static int SCAN_RADIUS = 16;
	public static int OUTER_SCAN_RADIUS = 32;
	public static int SAMPLES_PER_RUN = 48;
	public static int OUTER_SAMPLES_PER_RUN = 336;

	// Budget
	public static int PARTICLE_BUDGET = 160;
	public static final float LEAF_BUDGET_SHARE = 0.7F;
	public static final float POLLEN_BUDGET_SHARE = 0.25F;

	// Spawn chances
	public static final float SPRUCE_SPAWN_CHANCE = 0.10F;
	public static final float POPLAR_SPAWN_CHANCE = 0.6F;
	public static final float BROADLEAF_SPAWN_CHANCE = 0.15F;
	public static final float CHERRY_SPAWN_CHANCE = 0.9F;
	public static final float PALE_OAK_SPAWN_CHANCE = 0.2F;
	public static final float POLLEN_SPAWN_CHANCE = 0.35F;

	// Pollen
	public static final float POLLEN_HEIGHT_MIN = 0.4F;
	public static final float POLLEN_HEIGHT_RANGE = 1.4F;
	public static final int[] POLLEN_COLOURS = {0xFFF6D55C, 0xFFF9E79A, 0xFFFFF6D8, 0xFFE8C547, 0xFFD9E8A0};

	// Fixed tints
	public static final int NEEDLE_TINT = 0xFFD4A24A;
	public static final int RED_POPLAR_TINT = 0xFFD43C2F;
	public static final int ORANGE_POPLAR_TINT = 0xFFED7D1A;
	public static final int YELLOW_POPLAR_TINT = 0xFFFFC424;
	public static final int[] PALE_OAK_COLOURS = {0xFFD4D8CC, 0xFFC5CABB, 0xFFE2E4DA, 0xFFB8B5A6};

	// Biome-tinted leaves
	public static final float LEAF_BRIGHTNESS_JITTER = 0.10F;
	public static final float LEAF_HUE_JITTER = 0.05F;
	public static final int OAK_FALLBACK_TINT = 0xFF48B518;
	public static final int BIRCH_FALLBACK_TINT = 0xFF80A755;
	public static final int DARK_OAK_FALLBACK_TINT = 0xFF3F7A1E;

	// Autumn leaves
	public static final float OAK_TURNING_CHANCE = 0.12F;
	public static final int[] OAK_TURNING_COLOURS = {0xFFD9A43A, 0xFFC1652B, 0xFFB38B2E};
	public static final float BIRCH_TURNING_CHANCE = 0.20F;
	public static final int[] BIRCH_TURNING_COLOURS = {0xFFE9C94A, 0xFFF0DA6A};
	public static final float DARK_OAK_TURNING_CHANCE = 0.08F;
	public static final int[] DARK_OAK_TURNING_COLOURS = {0xFF7A5230, 0xFF94672F};
	public static final float TURNING_BLEND_MIN = 0.55F;
	public static final float TURNING_BLEND_MAX = 0.90F;

	// Cherry
	public static final float CHERRY_BRIGHTNESS_JITTER = 0.06F;
	public static final float CHERRY_PALE_CHANCE = 0.15F;
	public static final int CHERRY_PALE_TINT = 0xFFFFF4F7;

	// Wind
	public static final float WIND_STRENGTH = 0.04F;
	public static final int WIND_CHANGE_INTERVAL_TICKS = 400;
	public static final int GUST_MIN_INTERVAL_TICKS = 500;
	public static final int GUST_MAX_INTERVAL_TICKS = 700;
	public static final float GUST_MULTIPLIER = 2.5F;
	public static final int SHELTER_CHECK_INTERVAL_TICKS = 10;
	public static final float SHELTERED_WIND_FACTOR = 0.15F;
	public static final float WIND_RAIN_BOOST = 0.4F;
	public static final float WIND_THUNDER_BOOST = 0.5F;

	// Terrain wind
	public static final float WIND_EXPOSED = 1.5F;
	public static final float WIND_OPEN = 1.3F;
	public static final float WIND_FOREST = 0.75F;
	public static final float WIND_JUNGLE = 0.55F;
	public static final float WIND_DENSE = 0.45F;
	public static final float CANOPY_FULL_FRACTION = 0.15F;
	public static final float CANOPY_MAX_DAMPING = 0.5F;
	public static final float TERRAIN_SMOOTHING = 0.01F;
}
