package com.reusqi.foliageenhancer.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Randomly samples blocks around the player and spawns needle particles from
 * spruce leaves. Runs on the client tick thread only.
 */
public final class LeafScanner {
	private static final Logger LOGGER = LoggerFactory.getLogger(FoliageEnhancerClient.MOD_ID);

	private final BlockPos.MutableBlockPos samplePos = new BlockPos.MutableBlockPos();
	private ClientLevel lastLevel;
	private int ticksSinceScan;
	private int debugTicks;

	public void tick(final Minecraft client) {
		ClientLevel level = client.level;

		if (level != this.lastLevel) {
			this.lastLevel = level;
			ParticleBudget.reset();
			WindState.reset();
		}

		if (level == null || client.player == null) {
			return;
		}

		WindState.tick(level);

		if (FoliageSettings.DEBUG && ++this.debugTicks >= 100) {
			this.debugTicks = 0;
			LOGGER.info("Foliage Enhancer active particles: {}", ParticleBudget.active());
		}

		if (!FoliageSettings.ENABLED) {
			return;
		}

		if (++this.ticksSinceScan < FoliageSettings.SCAN_INTERVAL_TICKS) {
			return;
		}

		this.ticksSinceScan = 0;
		this.scan(level, client.player);
	}

	private void scan(final ClientLevel level, final LocalPlayer player) {
		if (ParticleBudget.isFull()) {
			return;
		}

		final int radius = FoliageSettings.SCAN_RADIUS;
		final int diameter = radius * 2 + 1;
		final int radiusSq = radius * radius;
		final int centerX = Mth.floor(player.getX());
		final int centerY = Mth.floor(player.getY());
		final int centerZ = Mth.floor(player.getZ());
		final RandomSource random = level.getRandom();

		for (int i = 0; i < FoliageSettings.SAMPLES_PER_RUN; i++) {
			int dx = random.nextInt(diameter) - radius;
			int dy = random.nextInt(diameter) - radius;
			int dz = random.nextInt(diameter) - radius;

			if (dx * dx + dy * dy + dz * dz > radiusSq) {
				continue;
			}

			this.samplePos.set(centerX + dx, centerY + dy, centerZ + dz);

			if (!level.isInValidBounds(this.samplePos)) {
				continue;
			}

			if (!level.isLoaded(this.samplePos)) {
				continue;
			}

			BlockState state = level.getBlockState(this.samplePos);
			Block block = state.getBlock();

			ParticleType<ColorParticleOption> type;
			int tint;
			float spawnChance;

			if (block == Blocks.SPRUCE_LEAVES) {
				if (!FoliageSettings.SPRUCE_NEEDLES_ENABLED) {
					continue;
				}
				type = FoliageEnhancerClient.NEEDLE;
				spawnChance = FoliageSettings.SPAWN_CHANCE;
				if (FoliageSettings.USE_BLOCK_TINT) {
					tint = level.getClientLeafTintColor(this.samplePos);
					if (tint == -1) {
						tint = FoliageSettings.SPRUCE_FALLBACK_TINT;
					}
				} else {
					tint = FoliageSettings.NEEDLE_TINT;
				}
			} else if (block == Blocks.RED_POPLAR_LEAVES) {
				if (!FoliageSettings.POPLAR_LEAVES_ENABLED) {
					continue;
				}
				type = FoliageEnhancerClient.POPLAR_LEAF;
				spawnChance = FoliageSettings.POPLAR_SPAWN_CHANCE;
				tint = FoliageSettings.RED_POPLAR_TINT;
			} else if (block == Blocks.ORANGE_POPLAR_LEAVES) {
				if (!FoliageSettings.POPLAR_LEAVES_ENABLED) {
					continue;
				}
				type = FoliageEnhancerClient.POPLAR_LEAF;
				spawnChance = FoliageSettings.POPLAR_SPAWN_CHANCE;
				tint = FoliageSettings.ORANGE_POPLAR_TINT;
			} else if (block == Blocks.YELLOW_POPLAR_LEAVES) {
				if (!FoliageSettings.POPLAR_LEAVES_ENABLED) {
					continue;
				}
				type = FoliageEnhancerClient.POPLAR_LEAF;
				spawnChance = FoliageSettings.POPLAR_SPAWN_CHANCE;
				tint = FoliageSettings.YELLOW_POPLAR_TINT;
			} else {
				continue;
			}

			int leafY = this.samplePos.getY();
			this.samplePos.setY(leafY - 1);

			if (!level.isInValidBounds(this.samplePos)) {
				continue;
			}

			BlockState below = level.getBlockState(this.samplePos);
			if (Block.isFaceFull(below.getCollisionShape(level, this.samplePos), Direction.UP)) {
				continue;
			}

			this.samplePos.setY(leafY);

			if (type == FoliageEnhancerClient.POPLAR_LEAF) {
				if (ParticleBudget.active() >= (int) (FoliageSettings.PARTICLE_BUDGET * FoliageSettings.POPLAR_BUDGET_SHARE)) {
					continue;
				}
			}

			if (random.nextFloat() >= spawnChance) {
				continue;
			}

			if (ParticleBudget.isFull()) {
				return;
			}

			level.addParticle(
				ColorParticleOption.create(type, tint),
				this.samplePos.getX() + random.nextDouble(),
				leafY - 0.05,
				this.samplePos.getZ() + random.nextDouble(),
				0.0,
				0.0,
				0.0
			);
		}
	}
}
