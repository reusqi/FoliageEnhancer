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
}
