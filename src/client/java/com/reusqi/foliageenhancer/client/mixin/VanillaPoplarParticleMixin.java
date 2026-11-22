package com.reusqi.foliageenhancer.client.mixin;

import com.reusqi.foliageenhancer.client.FoliageSettings;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Suppresses vanilla Poplar falling-leaf particles so our own POPLAR_LEAF
 * particles are the only ones that appear for Poplar trees. Only active when
 * the master switch and Poplar Leaves are both on. The scanner covers
 * vanilla's full 32-block particle range for Poplar (POPLAR_SCAN_RADIUS).
 */
@Mixin(ParticleEngine.class)
public class VanillaPoplarParticleMixin {
	@Inject(at = @At("HEAD"), method = "createParticle", cancellable = true)
	private void onCreateParticle(
		final ParticleOptions options,
		final double x,
		final double y,
		final double z,
		final double xa,
		final double ya,
		final double za,
		final CallbackInfoReturnable<Particle> cir
	) {
		// Hide vanilla Poplar particles only while our own Poplar leaves are
		// actually spawning, so Poplar trees always have exactly one set.
		if (!FoliageSettings.ENABLED || !FoliageSettings.POPLAR_LEAVES_ENABLED) {
			return;
		}

		final ParticleType<?> type = options.getType();
		if (type == ParticleTypes.RED_POPLAR_LEAVES
			|| type == ParticleTypes.ORANGE_POPLAR_LEAVES
			|| type == ParticleTypes.YELLOW_POPLAR_LEAVES) {
			cir.setReturnValue(null);
			cir.cancel();
		}
	}
}
