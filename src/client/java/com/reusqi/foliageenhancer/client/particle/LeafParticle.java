package com.reusqi.foliageenhancer.client.particle;

import com.reusqi.foliageenhancer.client.FoliageSettings;
import com.reusqi.foliageenhancer.client.ParticleBudget;
import com.reusqi.foliageenhancer.client.WindState;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * A small leaf or needle that falls slowly, spins, and drifts sideways. All
 * numbers come from {@link ParticleProfile}; this class only contains the
 * behaviour.
 */
public class LeafParticle extends SingleQuadParticle {
	private final ParticleProfile profile;
	private final float rollSpeed;
	private final double driftDirectionX;
	private final double driftDirectionZ;
	private final float driftPhaseStep;
	private float driftPhase;
	private boolean landed;
	private final BlockPos.MutableBlockPos shelterPos = new BlockPos.MutableBlockPos();
	private float windFactor = 1.0F;

	LeafParticle(
		final ClientLevel level,
		final double x,
		final double y,
		final double z,
		final TextureAtlasSprite sprite,
		final ParticleProfile profile
	) {
		super(level, x, y, z, sprite);
		this.profile = profile;

		this.quadSize = this.profile.size();
		this.setSize(this.profile.size(), this.profile.size());
		this.lifetime = this.profile.lifetime();

		this.yd = -this.profile.fallSpeed() * (0.7F + this.random.nextFloat() * 0.6F);

		this.rollSpeed = (this.random.nextFloat() * 2.0F - 1.0F) * this.profile.rotationSpeed();

		float driftAngle = this.random.nextFloat() * Mth.TWO_PI;
		this.driftDirectionX = Mth.cos(driftAngle);
		this.driftDirectionZ = Mth.sin(driftAngle);
		this.driftPhase = this.random.nextFloat() * Mth.TWO_PI;
		float driftPeriod = this.profile.driftPeriodTicks() * (0.7F + this.random.nextFloat() * 0.6F);
		this.driftPhaseStep = Mth.TWO_PI / driftPeriod;

		ParticleBudget.increment();
		if (this.profile.ambient()) {
			ParticleBudget.incrementAmbient();
		}
	}

	@Override
	protected SingleQuadParticle.Layer getLayer() {
		// TRANSLUCENT so the alpha fade below is actually rendered.
		return SingleQuadParticle.Layer.TRANSLUCENT;
	}

	@Override
	public void remove() {
		if (!this.removed) {
			ParticleBudget.decrement();
			if (this.profile.ambient()) {
				ParticleBudget.decrementAmbient();
			}
		}

		super.remove();
	}

	@Override
	public void tick() {
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;

		if (this.age++ >= this.lifetime) {
			this.remove();
			return;
		}

		// On first ground contact, shorten the remaining life to one fade so the
		// camera-facing quad does not stand upright on the ground for seconds.
		if (this.onGround && !this.landed) {
			this.landed = true;
			this.lifetime = Math.min(this.lifetime, this.age + this.profile.fadeTicks());
		}

		final int remaining = this.lifetime - this.age;
		final int fade = this.profile.fadeTicks();
		this.setAlpha(fade > 0 && remaining < fade ? (float) remaining / fade : 1.0F);

		if (!this.onGround) {
			this.driftPhase += this.driftPhaseStep;
			double drift = Mth.sin(this.driftPhase) * this.profile.driftSpeed();
			this.xd = this.driftDirectionX * drift;
			this.zd = this.driftDirectionZ * drift;
			// Re-check shelter every few ticks (staggered by spawn age) rather than per tick.
			if (this.age % FoliageSettings.SHELTER_CHECK_INTERVAL_TICKS == 1) {
				this.shelterPos.set(this.x, this.y, this.z);
				this.windFactor = this.level.canSeeSky(this.shelterPos) ? 1.0F : FoliageSettings.SHELTERED_WIND_FACTOR;
			}
			final float wind = this.profile.windResponse() * this.windFactor;
			this.xd += WindState.windX * wind;
			this.zd += WindState.windZ * wind;
			this.oRoll = this.roll;
			this.roll += this.rollSpeed;
		} else {
			this.xd = 0.0;
			this.zd = 0.0;
		}

		// 0.04 is vanilla's gravity scale (see Particle#tick).
		this.yd -= 0.04 * this.profile.gravity();
		this.move(this.xd, this.yd, this.zd);

		this.xd *= this.profile.drag();
		this.yd *= this.profile.drag();
		this.zd *= this.profile.drag();
	}

	public static final class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Provider(final SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(
			final SimpleParticleType options,
			final ClientLevel level,
			final double x,
			final double y,
			final double z,
			final double xAux,
			final double yAux,
			final double zAux,
			final RandomSource random
		) {
			if (ParticleBudget.isFull()) {
				return null;
			}

			return new LeafParticle(level, x, y, z, this.sprites.get(random), ParticleProfile.LEAF);
		}
	}

	public static final class NeedleProvider implements ParticleProvider<ColorParticleOption> {
		private final SpriteSet sprites;

		public NeedleProvider(final SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(
			final ColorParticleOption options,
			final ClientLevel level,
			final double x,
			final double y,
			final double z,
			final double xAux,
			final double yAux,
			final double zAux,
			final RandomSource random
		) {
			if (ParticleBudget.isFull()) {
				return null;
			}

			LeafParticle particle = new LeafParticle(level, x, y, z, this.sprites.get(random), ParticleProfile.NEEDLE);
			particle.setColor(options.getRed(), options.getGreen(), options.getBlue());
			return particle;
		}
	}

	public static final class PoplarProvider implements ParticleProvider<ColorParticleOption> {
		private final SpriteSet sprites;

		public PoplarProvider(final SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(
			final ColorParticleOption options,
			final ClientLevel level,
			final double x,
			final double y,
			final double z,
			final double xAux,
			final double yAux,
			final double zAux,
			final RandomSource random
		) {
			if (ParticleBudget.isFull()) {
				return null;
			}

			LeafParticle particle = new LeafParticle(level, x, y, z, this.sprites.get(random), ParticleProfile.POPLAR);
			particle.setColor(options.getRed(), options.getGreen(), options.getBlue());
			return particle;
		}
	}

	/**
	 * Generic provider for colour-carrying leaf types: one sprite picked at
	 * random from the type's variants, physics from the given profile, colour
	 * from the spawn option.
	 */
	public static final class TintedProvider implements ParticleProvider<ColorParticleOption> {
		private final SpriteSet sprites;
		private final ParticleProfile profile;

		public TintedProvider(final SpriteSet sprites, final ParticleProfile profile) {
			this.sprites = sprites;
			this.profile = profile;
		}

		@Override
		public Particle createParticle(
			final ColorParticleOption options,
			final ClientLevel level,
			final double x,
			final double y,
			final double z,
			final double xAux,
			final double yAux,
			final double zAux,
			final RandomSource random
		) {
			if (ParticleBudget.isFull()) {
				return null;
			}

			LeafParticle particle = new LeafParticle(level, x, y, z, this.sprites.get(random), this.profile);
			particle.setColor(options.getRed(), options.getGreen(), options.getBlue());
			return particle;
		}
	}
}
