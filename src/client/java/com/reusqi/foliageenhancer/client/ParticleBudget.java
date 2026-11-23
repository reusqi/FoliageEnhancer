package com.reusqi.foliageenhancer.client;

/**
 * Hard cap on particles created by this mod. Only the client tick thread
 * touches it, so plain ints are sufficient.
 */
public final class ParticleBudget {
	private static int active;
	private static int pollen;

	private ParticleBudget() {
	}

	public static boolean isFull() {
		return active >= FoliageSettings.PARTICLE_BUDGET;
	}

	public static int active() {
		return active;
	}

	public static int pollen() {
		return pollen;
	}

	public static void add(final boolean isPollen) {
		active++;
		if (isPollen) {
			pollen++;
		}
	}

	public static void remove(final boolean isPollen) {
		if (active > 0) {
			active--;
		}
		if (isPollen && pollen > 0) {
			pollen--;
		}
	}

	public static void reset() {
		active = 0;
		pollen = 0;
	}
}
