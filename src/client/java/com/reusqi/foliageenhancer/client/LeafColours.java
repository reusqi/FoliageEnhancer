package com.reusqi.foliageenhancer.client;

import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Per-leaf colour variation. Oak, birch and dark oak textures are white, so the
 * final colour is the biome tint (what vanilla uses) with small brightness and
 * hue wobble, plus a share of leaves already turning to autumn colours. Cherry
 * textures are already pink, so cherry returns a near-white multiplier.
 *
 * <p>Pure int maths, no allocation. Every number lives in FoliageSettings.
 */
public final class LeafColours {
	private LeafColours() {
	}

	public static int oak(final int biomeTint, final RandomSource random) {
		return vary(base(biomeTint, FoliageSettings.OAK_FALLBACK_TINT), FoliageSettings.OAK_TURNING_CHANCE,
			FoliageSettings.OAK_TURNING_COLOURS, random);
	}

	public static int birch(final int biomeTint, final RandomSource random) {
		return vary(base(biomeTint, FoliageSettings.BIRCH_FALLBACK_TINT), FoliageSettings.BIRCH_TURNING_CHANCE,
			FoliageSettings.BIRCH_TURNING_COLOURS, random);
	}

	public static int darkOak(final int biomeTint, final RandomSource random) {
		return vary(base(biomeTint, FoliageSettings.DARK_OAK_FALLBACK_TINT), FoliageSettings.DARK_OAK_TURNING_CHANCE,
			FoliageSettings.DARK_OAK_TURNING_COLOURS, random);
	}

	public static int cherry(final RandomSource random) {
		int colour = random.nextFloat() < FoliageSettings.CHERRY_PALE_CHANCE ? FoliageSettings.CHERRY_PALE_TINT : 0xFFFFFFFF;
		final float b = 1.0F - random.nextFloat() * FoliageSettings.CHERRY_BRIGHTNESS_JITTER;
		return scale(colour, b, b, b);
	}

	public static int paleOak(final RandomSource random) {
		final int[] c = FoliageSettings.PALE_OAK_COLOURS;
		final float b = 1.0F + (random.nextFloat() * 2.0F - 1.0F) * 0.05F;
		return scale(c[random.nextInt(c.length)], b, b, b);
	}

	private static int base(final int biomeTint, final int fallback) {
		return biomeTint == -1 ? fallback : biomeTint | 0xFF000000;
	}

	private static int vary(int colour, final float turningChance, final int[] turning, final RandomSource random) {
		if (turning.length > 0 && random.nextFloat() < turningChance) {
			final int target = turning[random.nextInt(turning.length)];
			final float t = Mth.lerp(random.nextFloat(), FoliageSettings.TURNING_BLEND_MIN, FoliageSettings.TURNING_BLEND_MAX);
			colour = lerp(colour, target, t);
		}
		final float b = 1.0F + (random.nextFloat() * 2.0F - 1.0F) * FoliageSettings.LEAF_BRIGHTNESS_JITTER;
		final float h = FoliageSettings.LEAF_HUE_JITTER;
		return scale(colour,
			b * (1.0F + (random.nextFloat() * 2.0F - 1.0F) * h),
			b * (1.0F + (random.nextFloat() * 2.0F - 1.0F) * h),
			b * (1.0F + (random.nextFloat() * 2.0F - 1.0F) * h));
	}

	private static int lerp(final int a, final int b, final float t) {
		return ARGB.color(255,
			(int) Mth.lerp(t, ARGB.red(a), ARGB.red(b)),
			(int) Mth.lerp(t, ARGB.green(a), ARGB.green(b)),
			(int) Mth.lerp(t, ARGB.blue(a), ARGB.blue(b)));
	}

	private static int scale(final int c, final float r, final float g, final float b) {
		return ARGB.color(255,
			Math.clamp((int) (ARGB.red(c) * r), 0, 255),
			Math.clamp((int) (ARGB.green(c) * g), 0, 255),
			Math.clamp((int) (ARGB.blue(c) * b), 0, 255));
	}
}
