package com.reusqi.foliageenhancer.client;

import com.reusqi.foliageenhancer.client.particle.LeafParticle;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class FoliageEnhancerClient implements ClientModInitializer {
	public static final String MOD_ID = "foliageenhancer";
	public static final SimpleParticleType LEAF = FabricParticleTypes.simple();
	public static final ParticleType<ColorParticleOption> NEEDLE = FabricParticleTypes.complex(
		ColorParticleOption::codec,
		ColorParticleOption::streamCodec
	);
	public static final ParticleType<ColorParticleOption> POPLAR_LEAF = FabricParticleTypes.complex(
		ColorParticleOption::codec,
		ColorParticleOption::streamCodec
	);

	private final LeafScanner leafScanner = new LeafScanner();

	@Override
	public void onInitializeClient() {
		FoliageConfig.load();
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "leaf"), LEAF);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "needle"), NEEDLE);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "poplar_leaf"), POPLAR_LEAF);
		ParticleProviderRegistry.getInstance().register(LEAF, LeafParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(NEEDLE, LeafParticle.NeedleProvider::new);
		ParticleProviderRegistry.getInstance().register(POPLAR_LEAF, LeafParticle.PoplarProvider::new);
		ClientTickEvents.END_CLIENT_TICK.register(this.leafScanner::tick);
	}
}
