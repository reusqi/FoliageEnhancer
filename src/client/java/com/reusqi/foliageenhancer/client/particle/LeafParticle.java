package com.reusqi.foliageenhancer.client.particle;

import com.reusqi.foliageenhancer.client.ParticleBudget;
import com.reusqi.foliageenhancer.client.WindState;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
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
	}

	@Override
	protected SingleQuadParticle.Layer getLayer() {
		return SingleQuadParticle.Layer.OPAQUE;
	}

	@Override
	public void remove() {
		if (!this.removed) {
			ParticleBudget.decrement();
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

		if (!this.onGround) {
			this.driftPhase += this.driftPhaseStep;
			double drift = Mth.sin(this.driftPhase) * this.profile.driftSpeed();
			this.xd = this.driftDirectionX * drift;
			this.zd = this.driftDirectionZ * drift;
			this.xd += WindState.windX * this.profile.windResponse();
			this.zd += WindState.windZ * this.profile.windResponse();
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
}
