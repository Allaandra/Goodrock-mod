package com.goodrock.worldgen;

import com.goodrock.GoodrockMod;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.PlacedFeature;

public final class ModWorldGen {
    public static final Feature<DefaultFeatureConfig> GOODROCK_FEATURE = Registry.register(
            Registries.FEATURE,
            GoodrockMod.id("goodrock_replacement"),
            new GoodrockFeature(DefaultFeatureConfig.CODEC)
    );

    public static final RegistryKey<PlacedFeature> GOODROCK_PLACED_KEY = RegistryKey.of(
            RegistryKeys.PLACED_FEATURE,
            GoodrockMod.id("goodrock_replacement")
    );

    private ModWorldGen() {
    }

    public static void register() {
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Feature.TOP_LAYER_MODIFICATION,
                GOODROCK_PLACED_KEY
        );
    }
}
