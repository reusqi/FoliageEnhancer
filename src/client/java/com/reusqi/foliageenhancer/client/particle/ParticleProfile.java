package com.reusqi.foliageenhancer.client.particle;

/**
 * Tunable values for a single leaf particle. Kept free of Minecraft types so it
 * stays easy to port, and so every number a designer might change lives here.
 *
 * @param size            quad edge length in blocks
 * @param fallSpeed       initial downward speed in blocks per tick (randomised per particle)
 * @param gravity         downward acceleration factor (vanilla scale is 0.04 per tick squared)
 * @param drag            fraction of velocity retained each tick (0..1, closer to 1 = floatier)
 * @param rotationSpeed   maximum angular velocity in radians per tick (sign is randomised)
 * @param driftSpeed      maximum sideways speed in blocks per tick
 * @param driftPeriodTicks ticks for one full back-and-forth drift cycle (randomised per particle)
 * @param lifetime        particle lifetime in ticks
 * @param windResponse    fraction of shared wind added to horizontal velocity each tick
 * @param fadeTicks       ticks spent fading out at end of life, and after landing on the ground
 */
public record ParticleProfile(
	float size,
	float fallSpeed,
	float gravity,
	float drag,
	float rotationSpeed,
	float driftSpeed,
	int driftPeriodTicks,
	int lifetime,
	float windResponse,
	int fadeTicks
) {
	/** Slow, wide leaf used by the hand-spawnable leaf particle. */
	public static final ParticleProfile LEAF = new ParticleProfile(
		0.08F,
		0.035F,
		0.02F,
		0.98F,
		0.06F,
		0.012F,
		260,
		220,
		1.0F,
		20
	);

	/** Smaller, slightly faster needle with less rotation. */
	public static final ParticleProfile NEEDLE = new ParticleProfile(
		0.055F,
		0.05F,
		0.02F,
		0.98F,
		0.025F,
		0.008F,
		180,
		160,
		0.6F,
		15
	);

	/** Slower-falling, wider-drifting tinted poplar leaf. */
	public static final ParticleProfile POPLAR = new ParticleProfile(
		0.20F,
		0.025F,
		0.015F,
		0.98F,
		0.05F,
		0.018F,
		340,
		260,
		1.0F,
		25
	);

	/** Oak: a medium leaf with a lazy, wide drift. */
	public static final ParticleProfile OAK = new ParticleProfile(
		0.14F, 0.03F, 0.018F, 0.98F, 0.055F, 0.015F, 300, 240, 1.0F, 20
	);

	/** Birch: small, light leaf that flutters more and catches the wind. */
	public static final ParticleProfile BIRCH = new ParticleProfile(
		0.12F, 0.026F, 0.016F, 0.98F, 0.075F, 0.019F, 240, 240, 1.15F, 20
	);

	/** Dark oak: big, heavier leaf that falls a little faster and spins slowly. */
	public static final ParticleProfile DARK_OAK = new ParticleProfile(
		0.16F, 0.036F, 0.02F, 0.98F, 0.04F, 0.012F, 340, 220, 0.85F, 20
	);

	/** Cherry: tiny, very light petal that tumbles fast and rides the wind longest. */
	public static final ParticleProfile CHERRY = new ParticleProfile(
		0.10F, 0.018F, 0.012F, 0.985F, 0.09F, 0.022F, 220, 300, 1.3F, 25
	);

	/**
	 * Pollen: a tiny mote that barely sinks, wanders slowly and is carried far
	 * by the wind. Long fade so it seems to dissolve into the light.
	 */
	public static final ParticleProfile POLLEN = new ParticleProfile(
		0.07F, 0.003F, 0.0015F, 0.99F, 0.0F, 0.008F, 160, 220, 1.4F, 45
	);

	/** Pale oak: a washed-out leaf that turns slowly and barely answers the wind. */
	public static final ParticleProfile PALE_OAK = new ParticleProfile(
		0.14F, 0.028F, 0.016F, 0.98F, 0.035F, 0.013F, 360, 260, 0.6F, 30
	);

	/** Ambient motes (pollen) count against their own share of the budget, not the leaves'. */
	public boolean ambient() {
		return this == POLLEN;
	}
}
