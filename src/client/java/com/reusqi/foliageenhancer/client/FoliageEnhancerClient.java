package com.reusqi.foliageenhancer.client;

import com.reusqi.foliageenhancer.client.particle.LeafParticle;
import com.reusqi.foliageenhancer.client.particle.ParticleProfile;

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

	public static final ParticleType<ColorParticleOption> OAK_LEAF = colourType();
	public static final ParticleType<ColorParticleOption> BIRCH_LEAF = colourType();
	public static final ParticleType<ColorParticleOption> DARK_OAK_LEAF = colourType();
	public static final ParticleType<ColorParticleOption> CHERRY_PETAL = colourType();
	public static final ParticleType<ColorParticleOption> POLLEN = colourType();
	public static final ParticleType<ColorParticleOption> PALE_OAK_LEAF = colourType();

	private static ParticleType<ColorParticleOption> colourType() {
		return FabricParticleTypes.complex(ColorParticleOption::codec, ColorParticleOption::streamCodec);
	}

	private final LeafScanner leafScanner = new LeafScanner();

	@Override
	public void onInitializeClient() {
		FoliageConfig.load();
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "leaf"), LEAF);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "needle"), NEEDLE);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "poplar_leaf"), POPLAR_LEAF);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "oak_leaf"), OAK_LEAF);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "birch_leaf"), BIRCH_LEAF);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "dark_oak_leaf"), DARK_OAK_LEAF);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "cherry_petal"), CHERRY_PETAL);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "pollen"), POLLEN);
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "pale_oak_leaf"), PALE_OAK_LEAF);
		ParticleProviderRegistry.getInstance().register(LEAF, LeafParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(OAK_LEAF, s -> new LeafParticle.TintedProvider(s, ParticleProfile.OAK));
		ParticleProviderRegistry.getInstance().register(BIRCH_LEAF, s -> new LeafParticle.TintedProvider(s, ParticleProfile.BIRCH));
		ParticleProviderRegistry.getInstance().register(DARK_OAK_LEAF, s -> new LeafParticle.TintedProvider(s, ParticleProfile.DARK_OAK));
		ParticleProviderRegistry.getInstance().register(CHERRY_PETAL, s -> new LeafParticle.TintedProvider(s, ParticleProfile.CHERRY));
		ParticleProviderRegistry.getInstance().register(POLLEN, s -> new LeafParticle.TintedProvider(s, ParticleProfile.POLLEN));
		ParticleProviderRegistry.getInstance().register(PALE_OAK_LEAF, s -> new LeafParticle.TintedProvider(s, ParticleProfile.PALE_OAK));
		ParticleProviderRegistry.getInstance().register(NEEDLE, LeafParticle.NeedleProvider::new);
		ParticleProviderRegistry.getInstance().register(POPLAR_LEAF, LeafParticle.PoplarProvider::new);
		ClientTickEvents.END_CLIENT_TICK.register(this.leafScanner::tick);
	}
}
