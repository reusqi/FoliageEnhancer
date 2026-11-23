package com.reusqi.foliageenhancer.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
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

	// Fixed-colour spawn options are immutable, so build them once instead of per spawn.
	private static final ColorParticleOption NEEDLE_OPTION =
		ColorParticleOption.create(FoliageEnhancerClient.NEEDLE, FoliageSettings.NEEDLE_TINT);
	private static final ColorParticleOption RED_POPLAR_OPTION =
		ColorParticleOption.create(FoliageEnhancerClient.POPLAR_LEAF, FoliageSettings.RED_POPLAR_TINT);
	private static final ColorParticleOption ORANGE_POPLAR_OPTION =
		ColorParticleOption.create(FoliageEnhancerClient.POPLAR_LEAF, FoliageSettings.ORANGE_POPLAR_TINT);
	private static final ColorParticleOption YELLOW_POPLAR_OPTION =
		ColorParticleOption.create(FoliageEnhancerClient.POPLAR_LEAF, FoliageSettings.YELLOW_POPLAR_TINT);

	private final BlockPos.MutableBlockPos samplePos = new BlockPos.MutableBlockPos();
	private ClientLevel lastLevel;
	private boolean pollenActive;
	/** Loaded inner-sphere samples and how many were leaves, for canopy density. */
	private int canopySamples;
	private int canopyLeaves;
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

		final Holder<Biome> biome = level.getBiome(player.blockPosition());

		// Pollen: decided once per scan from the player's surroundings, not per
		// sample. Only in a Flower Forest, in daylight, when it isn't raining.
		this.pollenActive = FoliageSettings.POLLEN_ENABLED
			&& level.isBrightOutside()
			&& !level.isRaining()
			&& biome.is(Biomes.FLOWER_FOREST);

		// Inner sphere: every supported leaf type. Also measures canopy density.
		this.canopySamples = 0;
		this.canopyLeaves = 0;
		this.scanPass(level, player, 0, FoliageSettings.SCAN_RADIUS, FoliageSettings.SAMPLES_PER_RUN, false);
		WindState.setTerrainTarget(this.terrainWind(biome));

		// Outer shell out to vanilla's particle range: only the leaf types whose
		// vanilla particles the mixin suppresses (Poplar, oak, birch, dark oak).
		final boolean anyReplaced = FoliageSettings.POPLAR_LEAVES_ENABLED
			|| FoliageSettings.CHERRY_PETALS_ENABLED
			|| FoliageSettings.PALE_OAK_LEAVES_ENABLED
			|| FoliageSettings.OAK_LEAVES_ENABLED
			|| FoliageSettings.BIRCH_LEAVES_ENABLED
			|| FoliageSettings.DARK_OAK_LEAVES_ENABLED;
		if (anyReplaced && FoliageSettings.POPLAR_SCAN_RADIUS > FoliageSettings.SCAN_RADIUS) {
			this.scanPass(
				level,
				player,
				FoliageSettings.SCAN_RADIUS,
				FoliageSettings.POPLAR_SCAN_RADIUS,
				FoliageSettings.POPLAR_OUTER_SAMPLES_PER_RUN,
				true
			);
		}
	}

	private void scanPass(
		final ClientLevel level,
		final LocalPlayer player,
		final int minRadius,
		final int radius,
		final int samples,
		final boolean replacedOnly
	) {
		final int diameter = radius * 2 + 1;
		final int radiusSq = radius * radius;
		final int minRadiusSq = minRadius * minRadius;
		final int centerX = Mth.floor(player.getX());
		final int centerY = Mth.floor(player.getY());
		final int centerZ = Mth.floor(player.getZ());
		final RandomSource random = level.getRandom();

		for (int i = 0; i < samples; i++) {
			if (ParticleBudget.isFull()) {
				return;
			}

			// Rejection-sample a point inside the sphere / shell. Re-drawing (bounded
			// to 8 tries) keeps "samples" meaning real in-range positions, instead of
			// silently discarding about half of them.
			int dx = 0;
			int dy = 0;
			int dz = 0;
			boolean found = false;
			for (int attempt = 0; attempt < 8; attempt++) {
				dx = random.nextInt(diameter) - radius;
				dy = random.nextInt(diameter) - radius;
				dz = random.nextInt(diameter) - radius;
				int distSq = dx * dx + dy * dy + dz * dz;
				if (distSq <= radiusSq && (minRadius == 0 || distSq > minRadiusSq)) {
					found = true;
					break;
				}
			}
			if (!found) {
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

			if (minRadius == 0) {
				this.canopySamples++;
				if (state.is(BlockTags.LEAVES)) {
					this.canopyLeaves++;
				}
			}

			ColorParticleOption option;
			float spawnChance;

			if (block == Blocks.SPRUCE_LEAVES) {
				if (replacedOnly || !FoliageSettings.SPRUCE_NEEDLES_ENABLED) {
					continue;
				}
				spawnChance = FoliageSettings.SPAWN_CHANCE;
				if (FoliageSettings.USE_BLOCK_TINT) {
					int tint = level.getClientLeafTintColor(this.samplePos);
					if (tint == -1) {
						tint = FoliageSettings.SPRUCE_FALLBACK_TINT;
					}
					// Block tint varies per position, so this path still allocates.
					option = ColorParticleOption.create(FoliageEnhancerClient.NEEDLE, tint);
				} else {
					option = NEEDLE_OPTION;
				}
			} else if (block == Blocks.RED_POPLAR_LEAVES) {
				if (!FoliageSettings.POPLAR_LEAVES_ENABLED) {
					continue;
				}
				spawnChance = FoliageSettings.POPLAR_SPAWN_CHANCE;
				option = RED_POPLAR_OPTION;
			} else if (block == Blocks.ORANGE_POPLAR_LEAVES) {
				if (!FoliageSettings.POPLAR_LEAVES_ENABLED) {
					continue;
				}
				spawnChance = FoliageSettings.POPLAR_SPAWN_CHANCE;
				option = ORANGE_POPLAR_OPTION;
			} else if (block == Blocks.YELLOW_POPLAR_LEAVES) {
				if (!FoliageSettings.POPLAR_LEAVES_ENABLED) {
					continue;
				}
				spawnChance = FoliageSettings.POPLAR_SPAWN_CHANCE;
				option = YELLOW_POPLAR_OPTION;
			} else if (block == Blocks.PALE_OAK_LEAVES) {
				if (!FoliageSettings.PALE_OAK_LEAVES_ENABLED) {
					continue;
				}
				spawnChance = FoliageSettings.PALE_OAK_SPAWN_CHANCE;
				option = ColorParticleOption.create(FoliageEnhancerClient.PALE_OAK_LEAF, LeafColours.paleOak(random));
			} else if (block == Blocks.CHERRY_LEAVES) {
				if (!FoliageSettings.CHERRY_PETALS_ENABLED) {
					continue;
				}
				spawnChance = FoliageSettings.CHERRY_SPAWN_CHANCE;
				option = ColorParticleOption.create(FoliageEnhancerClient.CHERRY_PETAL, LeafColours.cherry(random));
			} else if (isEnabledBroadleaf(block)) {
				spawnChance = FoliageSettings.BROADLEAF_SPAWN_CHANCE;
				// Biome-blended tint like vanilla's TINTED_LEAVES, then varied per leaf.
				final int biomeTint = level.getClientLeafTintColor(this.samplePos);
				if (block == Blocks.OAK_LEAVES) {
					option = ColorParticleOption.create(FoliageEnhancerClient.OAK_LEAF, LeafColours.oak(biomeTint, random));
				} else if (block == Blocks.BIRCH_LEAVES) {
					option = ColorParticleOption.create(FoliageEnhancerClient.BIRCH_LEAF, LeafColours.birch(biomeTint, random));
				} else {
					option = ColorParticleOption.create(FoliageEnhancerClient.DARK_OAK_LEAF, LeafColours.darkOak(biomeTint, random));
				}
			} else if (this.pollenActive && !replacedOnly && state.is(BlockTags.SMALL_FLOWERS)) {
				if (ParticleBudget.ambient() >= (int) (FoliageSettings.PARTICLE_BUDGET * FoliageSettings.POLLEN_BUDGET_SHARE)) {
					continue;
				}
				if (random.nextFloat() >= FoliageSettings.POLLEN_SPAWN_CHANCE) {
					continue;
				}
				final int[] colours = FoliageSettings.POLLEN_COLOURS;
				level.addParticle(
					ColorParticleOption.create(FoliageEnhancerClient.POLLEN, colours[random.nextInt(colours.length)]),
					this.samplePos.getX() + random.nextDouble(),
					this.samplePos.getY() + FoliageSettings.POLLEN_HEIGHT_MIN + random.nextFloat() * FoliageSettings.POLLEN_HEIGHT_RANGE,
					this.samplePos.getZ() + random.nextDouble(),
					0.0,
					0.0,
					0.0
				);
				continue;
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

			if (option.getType() != FoliageEnhancerClient.NEEDLE) {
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
				option,
				this.samplePos.getX() + random.nextDouble(),
				leafY - 0.05,
				this.samplePos.getZ() + random.nextDouble(),
				0.0,
				0.0,
				0.0
			);
		}
	}

	/** True when the block is oak / birch / dark oak leaves and that type is switched on. */
	public static boolean isEnabledBroadleaf(final Block block) {
		return block == Blocks.OAK_LEAVES && FoliageSettings.OAK_LEAVES_ENABLED
			|| block == Blocks.BIRCH_LEAVES && FoliageSettings.BIRCH_LEAVES_ENABLED
			|| block == Blocks.DARK_OAK_LEAVES && FoliageSettings.DARK_OAK_LEAVES_ENABLED;
	}

	/** Biome factor, then damped by the canopy the scanner actually found around the player. */
	private float terrainWind(final Holder<Biome> biome) {
		final float base;
		if (biome.is(Biomes.DARK_FOREST) || biome.is(Biomes.PALE_GARDEN)) {
			base = FoliageSettings.WIND_DENSE;
		} else if (biome.is(BiomeTags.IS_JUNGLE)) {
			base = FoliageSettings.WIND_JUNGLE;
		} else if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA)) {
			base = FoliageSettings.WIND_FOREST;
		} else if (biome.is(BiomeTags.IS_BEACH) || biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_MOUNTAIN)
			|| biome.is(BiomeTags.IS_HILL) || biome.is(Biomes.WINDSWEPT_HILLS) || biome.is(Biomes.STONY_SHORE)) {
			base = FoliageSettings.WIND_EXPOSED;
		} else if (biome.is(Biomes.PLAINS) || biome.is(Biomes.SUNFLOWER_PLAINS) || biome.is(Biomes.SNOWY_PLAINS)
			|| biome.is(Biomes.MEADOW) || biome.is(BiomeTags.IS_SAVANNA) || biome.is(BiomeTags.IS_BADLANDS)) {
			base = FoliageSettings.WIND_OPEN;
		} else {
			base = 1.0F;
		}

		if (this.canopySamples == 0) {
			return base;
		}
		final float fraction = (float) this.canopyLeaves / this.canopySamples;
		final float canopy = Math.min(1.0F, fraction / FoliageSettings.CANOPY_FULL_FRACTION);
		return base * (1.0F - FoliageSettings.CANOPY_MAX_DAMPING * canopy);
	}
}
