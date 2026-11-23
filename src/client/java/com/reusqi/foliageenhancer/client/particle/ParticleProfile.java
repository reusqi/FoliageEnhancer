package com.reusqi.foliageenhancer.client.particle;

/**
 * Tunable values for a single leaf particle.
 *
 * @param size             quad edge length in blocks
 * @param fallSpeed        initial downward speed in blocks per tick (randomised per particle)
 * @param gravity          downward acceleration factor (vanilla scale is 0.04 per tick squared)
 * @param drag             fraction of velocity retained each tick
 * @param rotationSpeed    maximum angular velocity in radians per tick (sign is randomised)
 * @param driftSpeed       maximum sideways speed in blocks per tick
 * @param driftPeriodTicks ticks for one full drift cycle (randomised per particle)
 * @param lifetime         particle lifetime in ticks
 * @param windResponse     fraction of shared wind added to horizontal velocity
 * @param fadeTicks        ticks spent fading out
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
	public static final ParticleProfile NEEDLE = new ParticleProfile(
		0.055F, 0.05F, 0.02F, 0.98F, 0.025F, 0.008F, 180, 160, 0.6F, 15
	);

	public static final ParticleProfile POPLAR = new ParticleProfile(
		0.20F, 0.025F, 0.015F, 0.98F, 0.05F, 0.018F, 340, 260, 1.0F, 25
	);

	public static final ParticleProfile OAK = new ParticleProfile(
		0.14F, 0.03F, 0.018F, 0.98F, 0.055F, 0.015F, 300, 240, 1.0F, 20
	);

	public static final ParticleProfile BIRCH = new ParticleProfile(
		0.12F, 0.026F, 0.016F, 0.98F, 0.075F, 0.019F, 240, 240, 1.15F, 20
	);

	public static final ParticleProfile DARK_OAK = new ParticleProfile(
		0.16F, 0.036F, 0.02F, 0.98F, 0.04F, 0.012F, 340, 220, 0.85F, 20
	);

	public static final ParticleProfile CHERRY = new ParticleProfile(
		0.10F, 0.018F, 0.012F, 0.985F, 0.09F, 0.022F, 220, 300, 1.3F, 25
	);

	public static final ParticleProfile PALE_OAK = new ParticleProfile(
		0.14F, 0.028F, 0.016F, 0.98F, 0.035F, 0.013F, 360, 260, 0.6F, 30
	);

	public static final ParticleProfile POLLEN = new ParticleProfile(
		0.07F, 0.003F, 0.0015F, 0.99F, 0.0F, 0.008F, 160, 220, 1.4F, 45
	);
}
