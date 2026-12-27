package com.goodrock.worldgen;

import com.goodrock.GoodrockMod;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModWorldGen {
    public static final MapCodec<GoodrockFeature> GOODROCK_FEATURE = Registry.register(
            BuiltInRegistries.FEATURE_TYPE,
            GoodrockMod.id("goodrock_replacement"),
            GoodrockFeature.CODEC
    );

    public static final ResourceKey<PlacedFeature> GOODROCK_PLACED_KEY = ResourceKey.create(
            Registries.PLACED_FEATURE,
            GoodrockMod.id("goodrock_replacement")
    );

    private ModWorldGen() {
    }

    public static void register() {
        // Ensures FEATURE_TYPE codec is initialized before dynamic registries load.
        @SuppressWarnings("unused")
        MapCodec<? extends Feature> registered = GOODROCK_FEATURE;
        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
                GOODROCK_PLACED_KEY
        );
    }
}
