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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * A leaf, needle, petal or pollen mote that falls, spins and drifts. All
 * numbers come from {@link ParticleProfile}.
 */
public class LeafParticle extends SingleQuadParticle {
	private final ParticleProfile profile;
	private final float rollSpeed;
	private final double driftDirectionX;
	private final double driftDirectionZ;
	private final float driftPhaseStep;
	private final BlockPos.MutableBlockPos shelterPos = new BlockPos.MutableBlockPos();
	private float driftPhase;
	private float windFactor = 1.0F;
	private boolean landed;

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

		this.quadSize = profile.size();
		this.setSize(profile.size(), profile.size());
		this.lifetime = profile.lifetime();

		this.yd = -profile.fallSpeed() * (0.7F + this.random.nextFloat() * 0.6F);
		this.rollSpeed = (this.random.nextFloat() * 2.0F - 1.0F) * profile.rotationSpeed();

		float driftAngle = this.random.nextFloat() * Mth.TWO_PI;
		this.driftDirectionX = Mth.cos(driftAngle);
		this.driftDirectionZ = Mth.sin(driftAngle);
		this.driftPhase = this.random.nextFloat() * Mth.TWO_PI;
		float driftPeriod = profile.driftPeriodTicks() * (0.7F + this.random.nextFloat() * 0.6F);
		this.driftPhaseStep = Mth.TWO_PI / driftPeriod;

		ParticleBudget.add(this.isPollen());
	}

	private boolean isPollen() {
		return this.profile == ParticleProfile.POLLEN;
	}

	@Override
	protected SingleQuadParticle.Layer getLayer() {
		return SingleQuadParticle.Layer.TRANSLUCENT;
	}

	@Override
	public void remove() {
		if (!this.removed) {
			ParticleBudget.remove(this.isPollen());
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

		// Fade out quickly once landed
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

	public static final class Provider implements ParticleProvider<ColorParticleOption> {
		private final SpriteSet sprites;
		private final ParticleProfile profile;

		public Provider(final SpriteSet sprites, final ParticleProfile profile) {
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
