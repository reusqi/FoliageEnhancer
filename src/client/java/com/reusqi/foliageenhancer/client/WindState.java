package com.reusqi.foliageenhancer.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Shared, client-side wind state. Updated once per client tick from the
 * END_CLIENT_TICK handler, never per particle. All fields are static floats
 * and the update is allocation-free.
 */
public final class WindState {
	public static float windX;
	public static float windZ;
	public static float targetX;
	public static float targetZ;

	private static int ticksSinceChange;
	private static int changeInterval;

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

		windX += (targetX - windX) * 0.01F;
		windZ += (targetZ - windZ) * 0.01F;
	}

	private static void pickNewTarget(final ClientLevel level) {
		final RandomSource random = level.getRandom();
		final float angle = random.nextFloat() * Mth.TWO_PI;
		float strength = FoliageSettings.WIND_STRENGTH;
		if (random.nextFloat() < FoliageSettings.WIND_GUST_CHANCE) {
			strength *= 2.0F;
		}
		targetX = Mth.cos(angle) * strength;
		targetZ = Mth.sin(angle) * strength;
	}

	public static void reset() {
		windX = 0.0F;
		windZ = 0.0F;
		targetX = 0.0F;
		targetZ = 0.0F;
		ticksSinceChange = 0;
		changeInterval = FoliageSettings.WIND_CHANGE_INTERVAL_TICKS;
	}
}
