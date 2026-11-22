package com.reusqi.foliageenhancer.client.mixin;

import com.reusqi.foliageenhancer.client.ParticleBudget;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * ParticleEngine#clearParticles drops every particle without calling
 * Particle#remove (resource reload, level change), so our counter would leak
 * upward. Reset it whenever the engine is cleared.
 */
@Mixin(ParticleEngine.class)
public class ParticleEngineBudgetMixin {
	@Inject(at = @At("TAIL"), method = "clearParticles")
	private void onClearParticles(final CallbackInfo ci) {
		ParticleBudget.reset();
	}
}
