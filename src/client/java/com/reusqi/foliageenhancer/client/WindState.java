package com.reusqi.foliageenhancer.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;

/**
 * Shared, client-side wind state. Updated once per client tick from the
 * END_CLIENT_TICK handler, never per particle. All fields are static floats
 * and the update is allocation-free.
 *
 * <p>The breeze is smoothed toward a new target every
 * {@link FoliageSettings#WIND_CHANGE_INTERVAL_TICKS} ticks. Separately, short
 * gusts occur on a random 500-700 tick timer; each gust applies a strength
 * multiplier (ramp up 20 ticks, hold 80, ramp down 40) to the breeze output
 * without feeding back into the smoothing, so there is no compounding.
 */
public final class WindState {
	public static float windX;
	public static float windZ;

	private static float breezeX;
	private static float breezeZ;
	private static float targetX;
	private static float targetZ;

	/** Smoothed terrain multiplier and the value it eases toward. */
	private static float terrain = 1.0F;
	private static float terrainTarget = 1.0F;

	private static int ticksSinceChange;
	private static int changeInterval;

	/** Ticks remaining until the next gust starts (counts down). */
	private static int gustIntervalTicks;
	/** Ticks remaining in the current gust envelope (&gt;0 means gusting). */
	private static int gustTicksLeft;

	private WindState() {
	}

	public static void tick(final ClientLevel level) {
		if (!FoliageSettings.WIND_ENABLED) {
			return;
		}

		ticksSinceChange++;
		if (ticksSinceChange >= changeInterval) {
			pickNewTarget(level);
			ticksSinceChange = 0;
			changeInterval = FoliageSettings.WIND_CHANGE_INTERVAL_TICKS;
		}

		breezeX += (targetX - breezeX) * 0.01F;
		breezeZ += (targetZ - breezeZ) * 0.01F;

		float intensity = 0.0F;
		if (gustTicksLeft > 0) {
			gustTicksLeft--;
			intensity = gustIntensity(gustTicksLeft);
			if (gustTicksLeft == 0) {
				gustIntervalTicks =
					level.getRandom().nextInt(FoliageSettings.GUST_MAX_INTERVAL_TICKS - FoliageSettings.GUST_MIN_INTERVAL_TICKS)
						+ FoliageSettings.GUST_MIN_INTERVAL_TICKS;
			}
		} else if (gustIntervalTicks > 0) {
			gustIntervalTicks--;
		} else {
			gustTicksLeft = 139; // first tick of the 140-tick envelope
			intensity = gustIntensity(gustTicksLeft);
			gustIntervalTicks =
				level.getRandom().nextInt(FoliageSettings.GUST_MAX_INTERVAL_TICKS - FoliageSettings.GUST_MIN_INTERVAL_TICKS)
					+ FoliageSettings.GUST_MIN_INTERVAL_TICKS;
		}

		terrain += (terrainTarget - terrain) * FoliageSettings.TERRAIN_SMOOTHING;

		final float gMult = 1.0F + (FoliageSettings.GUST_MULTIPLIER - 1.0F) * intensity;
		// Vanilla's rain/thunder levels already ease in and out over several seconds.
		final float weather = 1.0F
			+ FoliageSettings.WIND_RAIN_BOOST * level.getRainLevel(1.0F)
			+ FoliageSettings.WIND_THUNDER_BOOST * level.getThunderLevel(1.0F);
		windX = breezeX * gMult * terrain * weather;
		windZ = breezeZ * gMult * terrain * weather;
	}

	private static float gustIntensity(final int remaining) {
		// remaining: 139..0 after this tick's decrement; envelope 20/80/40.
		if (remaining >= 120) {
			return (140 - remaining) / 20.0F;
		}
		if (remaining >= 40) {
			return 1.0F;
		}
		return remaining / 40.0F;
	}

	private static void pickNewTarget(final ClientLevel level) {
		final float angle = level.getRandom().nextFloat() * Mth.TWO_PI;
		targetX = Mth.cos(angle) * FoliageSettings.WIND_STRENGTH;
		targetZ = Mth.sin(angle) * FoliageSettings.WIND_STRENGTH;
	}

	/** Set by the scanner from the player's surroundings; eased toward each tick. */
	public static void setTerrainTarget(final float target) {
		terrainTarget = target;
	}

	public static float terrain() {
		return terrain;
	}

	public static void reset() {
		terrain = 1.0F;
		terrainTarget = 1.0F;
		windX = 0.0F;
		windZ = 0.0F;
		breezeX = 0.0F;
		breezeZ = 0.0F;
		targetX = 0.0F;
		targetZ = 0.0F;
		ticksSinceChange = 0;
		changeInterval = FoliageSettings.WIND_CHANGE_INTERVAL_TICKS;
		gustIntervalTicks = 400;
		gustTicksLeft = 0;
	}
}
