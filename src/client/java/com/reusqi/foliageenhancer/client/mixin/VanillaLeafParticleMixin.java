package com.reusqi.foliageenhancer.client.mixin;

import com.reusqi.foliageenhancer.client.FoliageSettings;
import com.reusqi.foliageenhancer.client.LeafScanner;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hides vanilla leaf particles for trees this mod replaces. */
@Mixin(ParticleEngine.class)
public class VanillaLeafParticleMixin {
	private static final BlockPos.MutableBlockPos foliageenhancer$sourcePos = new BlockPos.MutableBlockPos();

	@Inject(at = @At("HEAD"), method = "createParticle", cancellable = true)
	private void foliageenhancer$hideVanillaLeaves(
		final ParticleOptions options,
		final double x,
		final double y,
		final double z,
		final double xa,
		final double ya,
		final double za,
		final CallbackInfoReturnable<Particle> cir
	) {
		if (!FoliageSettings.ENABLED) {
			return;
		}

		final ParticleType<?> type = options.getType();

		// Shared by several trees; check the block above
		if (type == ParticleTypes.TINTED_LEAVES) {
			final ClientLevel level = Minecraft.getInstance().level;
			if (level == null) {
				return;
			}
			foliageenhancer$sourcePos.set(Mth.floor(x), Mth.floor(y) + 1, Mth.floor(z));
			if (LeafScanner.isEnabledBroadleaf(level.getBlockState(foliageenhancer$sourcePos).getBlock())) {
				cir.setReturnValue(null);
			}
			return;
		}

		if (type == ParticleTypes.PALE_OAK_LEAVES) {
			if (FoliageSettings.PALE_OAK_LEAVES_ENABLED) {
				cir.setReturnValue(null);
			}
			return;
		}

		// Cherry
		if (type == ParticleTypes.CHERRY_LEAVES) {
			if (FoliageSettings.CHERRY_PETALS_ENABLED) {
				cir.setReturnValue(null);
			}
			return;
		}

		// Poplar
		if (!FoliageSettings.POPLAR_LEAVES_ENABLED) {
			return;
		}

		if (type == ParticleTypes.RED_POPLAR_LEAVES
			|| type == ParticleTypes.ORANGE_POPLAR_LEAVES
			|| type == ParticleTypes.YELLOW_POPLAR_LEAVES) {
			cir.setReturnValue(null);
		}
	}
}
