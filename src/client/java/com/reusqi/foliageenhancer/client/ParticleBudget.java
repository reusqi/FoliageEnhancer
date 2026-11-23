package com.reusqi.foliageenhancer.client;

/**
 * Hard cap on particles created by this mod. Only the client tick thread
 * touches it, so a plain int is sufficient.
 */
public final class ParticleBudget {
	private static int active;
	/** Ambient motes only (pollen), so their share is measured apart from leaves. */
	private static int ambient;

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
		ambient = 0;
	}

	public static void incrementAmbient() {
		ambient++;
	}

	public static void decrementAmbient() {
		if (ambient > 0) {
			ambient--;
		}
	}

	public static int ambient() {
		return ambient;
	}

	public static int active() {
		return active;
	}
}
