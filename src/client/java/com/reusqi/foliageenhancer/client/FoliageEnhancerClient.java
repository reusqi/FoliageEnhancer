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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class FoliageEnhancerClient implements ClientModInitializer {
	public static final String MOD_ID = "foliageenhancer";

	public static final ParticleType<ColorParticleOption> NEEDLE = colourType();
	public static final ParticleType<ColorParticleOption> POPLAR_LEAF = colourType();
	public static final ParticleType<ColorParticleOption> OAK_LEAF = colourType();
	public static final ParticleType<ColorParticleOption> BIRCH_LEAF = colourType();
	public static final ParticleType<ColorParticleOption> DARK_OAK_LEAF = colourType();
	public static final ParticleType<ColorParticleOption> CHERRY_PETAL = colourType();
	public static final ParticleType<ColorParticleOption> PALE_OAK_LEAF = colourType();
	public static final ParticleType<ColorParticleOption> POLLEN = colourType();

	private final LeafScanner leafScanner = new LeafScanner();

	@Override
	public void onInitializeClient() {
		FoliageConfig.load();
		register("needle", NEEDLE, ParticleProfile.NEEDLE);
		register("poplar_leaf", POPLAR_LEAF, ParticleProfile.POPLAR);
		register("oak_leaf", OAK_LEAF, ParticleProfile.OAK);
		register("birch_leaf", BIRCH_LEAF, ParticleProfile.BIRCH);
		register("dark_oak_leaf", DARK_OAK_LEAF, ParticleProfile.DARK_OAK);
		register("cherry_petal", CHERRY_PETAL, ParticleProfile.CHERRY);
		register("pale_oak_leaf", PALE_OAK_LEAF, ParticleProfile.PALE_OAK);
		register("pollen", POLLEN, ParticleProfile.POLLEN);
		ClientTickEvents.END_CLIENT_TICK.register(this.leafScanner::tick);
	}

	private static ParticleType<ColorParticleOption> colourType() {
		return FabricParticleTypes.complex(ColorParticleOption::codec, ColorParticleOption::streamCodec);
	}

	private static void register(final String name, final ParticleType<ColorParticleOption> type, final ParticleProfile profile) {
		Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, name), type);
		ParticleProviderRegistry.getInstance().register(type, sprites -> new LeafParticle.Provider(sprites, profile));
	}
}
