package com.reusqi.foliageenhancer.client;

/**
 * Hard cap on particles created by this mod. Only the client tick thread
 * touches it, so a plain int is sufficient.
 */
public final class ParticleBudget {
	private static int active;

	private ParticleBudget() {
	}

	public static boolean isFull() {
		return active >= FoliageSettings.PARTICLE_BUDGET;
	}

	public static void increment() {
		active++;
	}

	public static void decrement() {
		if (active > 0) {
			active--;
		}
	}

	public static void reset() {
		active = 0;
	}

	public static int active() {
		return active;
	}
}
