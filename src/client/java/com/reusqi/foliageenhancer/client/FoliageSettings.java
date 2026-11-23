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

	// ---- terrain-aware wind --------------------------------------------
	// Final wind = breeze x gust x terrain. Terrain = biome factor, reduced
	// further by how much canopy the scanner actually finds around you.

	/** Open, exposed ground: beaches, oceans, mountains, windswept hills. */
	public static final float WIND_EXPOSED = 1.5F;

	/** Open grassland: plains, meadows, savanna, badlands. */
	public static final float WIND_OPEN = 1.3F;

	/** Ordinary forests and taiga. */
	public static final float WIND_FOREST = 0.75F;

	/** Jungle. */
	public static final float WIND_JUNGLE = 0.55F;

	/** Dark Forest and Pale Garden: dense, still canopies. */
	public static final float WIND_DENSE = 0.45F;

	/** Share of sampled blocks that are leaves at which canopy damping is full. */
	public static final float CANOPY_FULL_FRACTION = 0.15F;

	/** Most the local canopy can cut the wind (0.5 = down to half). */
	public static final float CANOPY_MAX_DAMPING = 0.5F;

	/** Per-tick smoothing toward the terrain target, so walking out of a forest ramps up over ~5 s. */
	public static final float TERRAIN_SMOOTHING = 0.01F;

	/** Extra wind at full rain (0.4 = +40%). Uses vanilla's smoothly fading rain level. */
	public static final float WIND_RAIN_BOOST = 0.4F;

	/** Further extra wind at full thunder, on top of rain. */
	public static final float WIND_THUNDER_BOOST = 0.5F;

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

	/** Our oak leaves (biome-tinted), replacing vanilla's oak leaf particles. */
	public static boolean OAK_LEAVES_ENABLED = true;

	/** Our birch leaves (biome-tinted), replacing vanilla's birch leaf particles. */
	public static boolean BIRCH_LEAVES_ENABLED = true;

	/** Our dark oak leaves (biome-tinted), replacing vanilla's dark oak leaf particles. */
	public static boolean DARK_OAK_LEAVES_ENABLED = true;

	/** Our cherry petals, replacing vanilla's cherry leaf particles. */
	public static boolean CHERRY_PETALS_ENABLED = true;

	/** Pollen motes drifting over flowers in Flower Forests, on clear days. */
	public static boolean POLLEN_ENABLED = true;

	/** Chance to spawn pollen once a small flower is found in a Flower Forest. */
	public static final float POLLEN_SPAWN_CHANCE = 0.35F;

	/** Our pale oak leaves, replacing vanilla's pale oak leaf particles. */
	public static boolean PALE_OAK_LEAVES_ENABLED = true;

	/** Vanilla pale oak sheds 2x as often as oak, so a little above oak's chance. */
	public static final float PALE_OAK_SPAWN_CHANCE = 0.2F;

	/** Washed-out greys with a faint green-beige, matching the biome's colourless canopy. */
	public static final int[] PALE_OAK_COLOURS = {0xFFD4D8CC, 0xFFC5CABB, 0xFFE2E4DA, 0xFFB8B5A6};

	/** Most pollen motes alive at once, as a share of the cap (counted separately from leaves). */
	public static final float POLLEN_BUDGET_SHARE = 0.25F;

	/** Pollen appears this many blocks above the flower (min..min+range). */
	public static final float POLLEN_HEIGHT_MIN = 0.4F;
	public static final float POLLEN_HEIGHT_RANGE = 1.4F;

	/** Warm motes: mostly golden, some cream, a few pale green. */
	public static final int[] POLLEN_COLOURS = {0xFFF6D55C, 0xFFF9E79A, 0xFFFFF6D8, 0xFFE8C547, 0xFFD9E8A0};

	/** Chance to spawn once a valid oak / birch / dark oak leaf block is found (P). */
	public static final float BROADLEAF_SPAWN_CHANCE = 0.15F;

	/** Cherry groves shed far more than other trees (vanilla: 10x oak). */
	public static final float CHERRY_SPAWN_CHANCE = 0.9F;

	// ---- colour palette -------------------------------------------------
	// Oak / birch / dark oak textures are white, so all colour comes from here.
	// Each leaf starts from the biome tint (like vanilla) and is then varied
	// so a canopy never sheds identical copies.

	/** +/- brightness variation applied to every tinted leaf (0.10 = +/-10%). */
	public static final float LEAF_BRIGHTNESS_JITTER = 0.10F;

	/** +/- per-channel hue wobble, keeps greens from looking flat. */
	public static final float LEAF_HUE_JITTER = 0.05F;

	/** Fallback when getClientLeafTintColor returns -1. */
	public static final int OAK_FALLBACK_TINT = 0xFF48B518;
	public static final int BIRCH_FALLBACK_TINT = 0xFF80A755;
	public static final int DARK_OAK_FALLBACK_TINT = 0xFF3F7A1E;

	/** Share of oak leaves that are already turning: gold or russet. */
	public static final float OAK_TURNING_CHANCE = 0.12F;
	public static final int[] OAK_TURNING_COLOURS = {0xFFD9A43A, 0xFFC1652B, 0xFFB38B2E};

	/** Birch turns butter-yellow early, so a larger share of its leaves are gold. */
	public static final float BIRCH_TURNING_CHANCE = 0.20F;
	public static final int[] BIRCH_TURNING_COLOURS = {0xFFE9C94A, 0xFFF0DA6A};

	/** Dark oak sheds the odd dry brown leaf from its dense canopy. */
	public static final float DARK_OAK_TURNING_CHANCE = 0.08F;
	public static final int[] DARK_OAK_TURNING_COLOURS = {0xFF7A5230, 0xFF94672F};

	/** How far a turning leaf blends from green to its autumn colour (min..max). */
	public static final float TURNING_BLEND_MIN = 0.55F;
	public static final float TURNING_BLEND_MAX = 0.90F;

	/**
	 * Cherry textures are already pink, so this is a multiplier: mostly white
	 * (true colour) with a soft brightness wobble and the occasional paler petal.
	 */
	public static final float CHERRY_BRIGHTNESS_JITTER = 0.06F;
	public static final float CHERRY_PALE_CHANCE = 0.15F;
	public static final int CHERRY_PALE_TINT = 0xFFFFF4F7;

	/** Chance to spawn once a valid poplar leaf block is found (P). */
	public static final float POPLAR_SPAWN_CHANCE = 0.6F;

	/**
	 * Poplar and broadleaf (oak / birch / dark oak) leaves may not spawn when
	 * the active count is at or above this share of the cap, leaving room for
	 * needles.
	 */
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
	 * Outer scan radius for the leaf types we replace vanilla particles for
	 * (Poplar, oak, birch, dark oak). 32 matches vanilla's particle range
	 * (ClientLevel drops particles further than 32 blocks from the camera).
	 */
	public static int POPLAR_SCAN_RADIUS = 32;

	/**
	 * Extra samples per run, for replaced leaf types only, in the shell between SCAN_RADIUS and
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
