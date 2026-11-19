package com.reusqi.foliageenhancer.client;

import com.reusqi.foliageenhancer.client.particle.LeafParticle;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class FoliageEnhancerClient implements ClientModInitializer {
	public static final String MOD_ID = "foliageenhancer";
	public static final SimpleParticleType LEAF = FabricParticleTypes.simple();

	@Override
	public void onInitializeClient() {
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "leaf"), LEAF);
		ParticleProviderRegistry.getInstance().register(LEAF, LeafParticle.Provider::new);
	}
}
