package com.reusqi.foliageenhancer.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * User settings, saved to {@code config/foliageenhancer.properties}.
 *
 * <p>Uses plain {@link Properties} so no extra dependency is needed. Missing or
 * invalid values fall back to defaults and are clamped to safe ranges, and the
 * file is re-written so it always lists every option. {@link #apply()} copies
 * the user values into {@link FoliageSettings}, which the rest of the mod reads.
 */
public final class FoliageConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger(FoliageEnhancerClient.MOD_ID);
	private static final String FILE_NAME = "foliageenhancer.properties";

	/** Quality presets. CUSTOM uses the density / budget / range values below. */
	public enum Preset {
		PERFORMANCE(0.5F, 80, 24),
		BALANCED(1.0F, 160, 32),
		HIGH(1.5F, 300, 32),
		CUSTOM(1.0F, 160, 32);

		public final float density;
		public final int budget;
		public final int range;

		Preset(final float density, final int budget, final int range) {
			this.density = density;
			this.budget = budget;
			this.range = range;
		}
	}

	public static final float MIN_DENSITY = 0.1F;
	public static final float MAX_DENSITY = 3.0F;
	public static final int MIN_BUDGET = 20;
	public static final int MAX_BUDGET = 1000;
	public static final int MIN_RANGE = 8;
	public static final int MAX_RANGE = 32;

	// ---- user values (defaults = BALANCED) ----
	public static boolean enabled = true;
	public static boolean spruceNeedles = true;
	public static boolean poplarLeaves = true;
	public static boolean oakLeaves = true;
	public static boolean birchLeaves = true;
	public static boolean darkOakLeaves = true;
	public static boolean cherryPetals = true;
	public static boolean pollen = true;
	public static boolean paleOakLeaves = true;
	public static boolean wind = true;
	public static boolean debug = false;
	public static Preset preset = Preset.BALANCED;
	/** Used only when preset == CUSTOM. */
	public static float density = 1.0F;
	/** Used only when preset == CUSTOM. */
	public static int particleBudget = 160;
	/** Used only when preset == CUSTOM. */
	public static int particleRange = 32;

	private FoliageConfig() {
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}

	/** Load from disk (creating the file if missing), then apply. Never throws. */
	public static void load() {
		final Path file = path();
		final Properties props = new Properties();
		if (Files.exists(file)) {
			try (InputStream in = Files.newInputStream(file)) {
				props.load(in);
			} catch (IOException | IllegalArgumentException e) {
				LOGGER.warn("Could not read {}, using defaults", file, e);
			}
		}

		enabled = bool(props, "enabled", enabled);
		spruceNeedles = bool(props, "spruce_needles", spruceNeedles);
		poplarLeaves = bool(props, "poplar_leaves", poplarLeaves);
		oakLeaves = bool(props, "oak_leaves", oakLeaves);
		birchLeaves = bool(props, "birch_leaves", birchLeaves);
		darkOakLeaves = bool(props, "dark_oak_leaves", darkOakLeaves);
		cherryPetals = bool(props, "cherry_petals", cherryPetals);
		pollen = bool(props, "pollen", pollen);
		paleOakLeaves = bool(props, "pale_oak_leaves", paleOakLeaves);
		wind = bool(props, "wind", wind);
		debug = bool(props, "debug", debug);
		preset = presetOf(props.getProperty("preset"), preset);
		density = clamp(flt(props, "density", density), MIN_DENSITY, MAX_DENSITY);
		particleBudget = clamp(integer(props, "particle_budget", particleBudget), MIN_BUDGET, MAX_BUDGET);
		particleRange = clamp(integer(props, "particle_range", particleRange), MIN_RANGE, MAX_RANGE);

		apply();
		save();
	}

	/** Write current values to disk. Never throws. */
	public static void save() {
		final Path file = path();
		final Properties props = new Properties();
		props.setProperty("enabled", Boolean.toString(enabled));
		props.setProperty("spruce_needles", Boolean.toString(spruceNeedles));
		props.setProperty("poplar_leaves", Boolean.toString(poplarLeaves));
		props.setProperty("oak_leaves", Boolean.toString(oakLeaves));
		props.setProperty("birch_leaves", Boolean.toString(birchLeaves));
		props.setProperty("dark_oak_leaves", Boolean.toString(darkOakLeaves));
		props.setProperty("cherry_petals", Boolean.toString(cherryPetals));
		props.setProperty("pollen", Boolean.toString(pollen));
		props.setProperty("pale_oak_leaves", Boolean.toString(paleOakLeaves));
		props.setProperty("wind", Boolean.toString(wind));
		props.setProperty("debug", Boolean.toString(debug));
		props.setProperty("preset", preset.name().toLowerCase(Locale.ROOT));
		props.setProperty("density", Float.toString(density));
		props.setProperty("particle_budget", Integer.toString(particleBudget));
		props.setProperty("particle_range", Integer.toString(particleRange));

		try {
			Files.createDirectories(file.getParent());
			try (OutputStream out = Files.newOutputStream(file)) {
				props.store(out, "Foliage Enhancer settings\n"
					+ "preset: performance | balanced | high | custom\n"
					+ "density, particle_budget and particle_range are only used when preset=custom\n"
					+ "density: " + MIN_DENSITY + "-" + MAX_DENSITY
					+ ", particle_budget: " + MIN_BUDGET + "-" + MAX_BUDGET
					+ ", particle_range (blocks): " + MIN_RANGE + "-" + MAX_RANGE);
			}
		} catch (IOException e) {
			LOGGER.warn("Could not write {}", file, e);
		}
	}

	/** Copy user values into FoliageSettings. Call after any change. */
	public static void apply() {
		final float d = preset == Preset.CUSTOM ? density : preset.density;
		final int budget = preset == Preset.CUSTOM ? particleBudget : preset.budget;
		final int range = preset == Preset.CUSTOM ? particleRange : preset.range;

		FoliageSettings.ENABLED = enabled;
		FoliageSettings.SPRUCE_NEEDLES_ENABLED = spruceNeedles;
		FoliageSettings.POPLAR_LEAVES_ENABLED = poplarLeaves;
		FoliageSettings.OAK_LEAVES_ENABLED = oakLeaves;
		FoliageSettings.BIRCH_LEAVES_ENABLED = birchLeaves;
		FoliageSettings.DARK_OAK_LEAVES_ENABLED = darkOakLeaves;
		FoliageSettings.CHERRY_PETALS_ENABLED = cherryPetals;
		FoliageSettings.POLLEN_ENABLED = pollen;
		FoliageSettings.PALE_OAK_LEAVES_ENABLED = paleOakLeaves;
		FoliageSettings.WIND_ENABLED = wind;
		FoliageSettings.DEBUG = debug;

		FoliageSettings.PARTICLE_BUDGET = budget;
		FoliageSettings.SCAN_RADIUS = Math.min(FoliageSettings.BASE_SCAN_RADIUS, range);
		FoliageSettings.POPLAR_SCAN_RADIUS = range;
		FoliageSettings.SAMPLES_PER_RUN = Math.max(1, Math.round(FoliageSettings.BASE_SAMPLES_PER_RUN * d));

		// Keep outer-shell sample density equal to the inner sphere: scale by
		// shell volume relative to the default 16..32 shell.
		final int inner = FoliageSettings.SCAN_RADIUS;
		final double shell = (double) range * range * range - (double) inner * inner * inner;
		final double baseShell = 32.0 * 32 * 32 - 16.0 * 16 * 16;
		FoliageSettings.POPLAR_OUTER_SAMPLES_PER_RUN =
			shell <= 0 ? 0 : (int) Math.round(FoliageSettings.BASE_POPLAR_OUTER_SAMPLES_PER_RUN * d * shell / baseShell);
	}

	private static boolean bool(final Properties p, final String key, final boolean def) {
		final String v = p.getProperty(key);
		if (v == null) {
			return def;
		}
		final String s = v.trim().toLowerCase(Locale.ROOT);
		if (s.equals("true")) {
			return true;
		}
		if (s.equals("false")) {
			return false;
		}
		return def;
	}

	private static int integer(final Properties p, final String key, final int def) {
		try {
			final String v = p.getProperty(key);
			return v == null ? def : Integer.parseInt(v.trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static float flt(final Properties p, final String key, final float def) {
		try {
			final String v = p.getProperty(key);
			final float f = v == null ? def : Float.parseFloat(v.trim());
			return Float.isFinite(f) ? f : def;
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static Preset presetOf(final String v, final Preset def) {
		if (v == null) {
			return def;
		}
		try {
			return Preset.valueOf(v.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return def;
		}
	}

	private static int clamp(final int v, final int lo, final int hi) {
		return Math.max(lo, Math.min(hi, v));
	}

	private static float clamp(final float v, final float lo, final float hi) {
		return Math.max(lo, Math.min(hi, v));
	}
}
