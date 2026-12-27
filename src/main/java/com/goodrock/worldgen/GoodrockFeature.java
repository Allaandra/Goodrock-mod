package com.goodrock.worldgen;

import com.goodrock.GoodrockConstants;
import com.goodrock.config.GoodrockConfig;
import com.goodrock.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class GoodrockFeature implements Feature {
    public static final MapCodec<GoodrockFeature> CODEC = MapCodec.unit(GoodrockFeature::new);

    @Override
    public MapCodec<GoodrockFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        double replaceChance = GoodrockConfig.get().replaceChance;
        if (replaceChance <= 0.0) {
            return false;
        }

        if (level.getLevel().dimension() != Level.OVERWORLD) {
            return false;
        }

        int startX = (origin.getX() >> 4) << 4;
        int startZ = (origin.getZ() >> 4) << 4;
        int minY = Math.max(level.getMinY(), GoodrockConstants.MIN_BEDROCK_Y);
        int maxY = Math.min(level.getMaxY(), GoodrockConstants.MAX_BEDROCK_Y);

        if (minY > maxY) {
            return false;
        }

        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        boolean replacedAny = false;

        for (int y = minY; y <= maxY; y++) {
            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    mutable.set(startX + dx, y, startZ + dz);
                    if (level.getBlockState(mutable).is(Blocks.BEDROCK) && random.nextDouble() < replaceChance) {
                        level.setBlock(mutable, ModBlocks.GOODROCK.defaultBlockState(), Block.UPDATE_CLIENTS);
                        replacedAny = true;
                    }
                }
            }
        }

        return replacedAny;
    }
}
