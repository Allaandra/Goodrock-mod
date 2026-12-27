package com.goodrock.compat.jade;

import com.goodrock.registry.ModBlocks;
import net.minecraft.block.Blocks;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class GoodrockJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.addRayTraceCallback((hitResult, accessor, originalAccessor) -> {
            if (accessor instanceof BlockAccessor blockAccessor
                    && blockAccessor.getBlockState().isOf(ModBlocks.GOODROCK)) {
                return registration.blockAccessor()
                        .from(blockAccessor)
                        .blockState(Blocks.BEDROCK.getDefaultState())
                        .build();
            }
            return accessor;
        });
    }
}
