package com.reusqi.foliageenhancer.client.mixin;

import com.reusqi.foliageenhancer.client.ParticleBudget;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Resets the particle count when the engine is cleared. */
@Mixin(ParticleEngine.class)
public class ParticleEngineBudgetMixin {
	@Inject(at = @At("TAIL"), method = "clearParticles")
	private void foliageenhancer$resetBudget(final CallbackInfo ci) {
		ParticleBudget.reset();
	}
}
