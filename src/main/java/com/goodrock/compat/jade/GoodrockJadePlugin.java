package com.goodrock.compat.jade;

import com.goodrock.registry.ModBlocks;
import net.minecraft.block.Blocks;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.ui.BoxProgress;
import snownee.jade.api.ui.MessageType;

@WailaPlugin
public class GoodrockJadePlugin implements IWailaPlugin {
    private static final int SUPPRESS_PROGRESS_PRIORITY = -1000;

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

        registration.addTooltipCollectedCallback((box, accessor) -> {
            if (accessor instanceof BlockAccessor blockAccessor
                    && blockAccessor.getLevel() != null
                    && blockAccessor.getLevel().getBlockState(blockAccessor.getPosition()).isOf(ModBlocks.GOODROCK)) {
                box.addProgressProvider(
                        SUPPRESS_PROGRESS_PRIORITY,
                        (b, a, pt) -> new BoxProgress(0.0f, MessageType.NORMAL, 0x00000000, 0.0f)
                );
            }
        });
    }
}
