package com.goodrock.worldgen;

import com.goodrock.GoodrockConstants;
import com.goodrock.config.GoodrockConfig;
import com.goodrock.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class GoodrockFeature extends Feature<DefaultFeatureConfig> {
    public GoodrockFeature(Codec<DefaultFeatureConfig> configCodec) {
        super(configCodec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        double replaceChance = GoodrockConfig.get().replaceChance;
        if (replaceChance <= 0.0) {
            return false;
        }

        StructureWorldAccess world = context.getWorld();
        if (world.toServerWorld().getRegistryKey() != World.OVERWORLD) {
            return false;
        }

        BlockPos origin = context.getOrigin();
        int startX = (origin.getX() >> 4) << 4;
        int startZ = (origin.getZ() >> 4) << 4;
        int minY = Math.max(world.getBottomY(), GoodrockConstants.MIN_BEDROCK_Y);
        int maxY = Math.min(world.getTopYInclusive(), GoodrockConstants.MAX_BEDROCK_Y);

        if (minY > maxY) {
            return false;
        }

        Random random = context.getRandom();
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        boolean replacedAny = false;

        for (int y = minY; y <= maxY; y++) {
            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    mutable.set(startX + dx, y, startZ + dz);
                    if (world.getBlockState(mutable).isOf(Blocks.BEDROCK) && random.nextDouble() < replaceChance) {
                        world.setBlockState(mutable, ModBlocks.GOODROCK.getDefaultState(), Block.NOTIFY_LISTENERS);
                        replacedAny = true;
                    }
                }
            }
        }

        return replacedAny;
    }
}
