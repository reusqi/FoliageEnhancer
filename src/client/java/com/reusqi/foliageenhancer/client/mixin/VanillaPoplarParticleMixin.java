package com.reusqi.foliageenhancer.client.mixin;

import com.reusqi.foliageenhancer.client.FoliageSettings;
import com.reusqi.foliageenhancer.client.LeafScanner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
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
	private static final BlockPos.MutableBlockPos FOLIAGEENHANCER$SOURCE = new BlockPos.MutableBlockPos();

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
		if (!FoliageSettings.ENABLED) {
			return;
		}

		final ParticleType<?> type = options.getType();

		// Vanilla TINTED_LEAVES is shared by oak, birch, dark oak, jungle,
		// acacia and mangrove. ParticleUtils.spawnParticleBelow places it at
		// leafPos.y - 0.05, so the source leaf block is floor(y) + 1. Only hide
		// it when that block is one of the types we replace and it's enabled.
		if (type == ParticleTypes.TINTED_LEAVES) {
			final ClientLevel level = Minecraft.getInstance().level;
			if (level == null) {
				return;
			}
			FOLIAGEENHANCER$SOURCE.set(Mth.floor(x), Mth.floor(y) + 1, Mth.floor(z));
			if (LeafScanner.isEnabledBroadleaf(level.getBlockState(FOLIAGEENHANCER$SOURCE).getBlock())) {
				cir.setReturnValue(null);
				cir.cancel();
			}
			return;
		}

		if (type == ParticleTypes.PALE_OAK_LEAVES) {
			if (FoliageSettings.PALE_OAK_LEAVES_ENABLED) {
				cir.setReturnValue(null);
				cir.cancel();
			}
			return;
		}

		// Cherry has its own vanilla particle type, so it can be matched directly.
		if (type == ParticleTypes.CHERRY_LEAVES) {
			if (FoliageSettings.CHERRY_PETALS_ENABLED) {
				cir.setReturnValue(null);
				cir.cancel();
			}
			return;
		}

		// Hide vanilla Poplar particles only while our own Poplar leaves are
		// actually spawning, so Poplar trees always have exactly one set.
		if (!FoliageSettings.POPLAR_LEAVES_ENABLED) {
			return;
		}

		if (type == ParticleTypes.RED_POPLAR_LEAVES
			|| type == ParticleTypes.ORANGE_POPLAR_LEAVES
			|| type == ParticleTypes.YELLOW_POPLAR_LEAVES) {
			cir.setReturnValue(null);
			cir.cancel();
		}
	}
}
