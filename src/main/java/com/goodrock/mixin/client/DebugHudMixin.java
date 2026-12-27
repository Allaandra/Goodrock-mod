package com.goodrock.mixin.client;

import com.goodrock.registry.ModBlocks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.components.debug.DebugEntryLookingAt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({DebugEntryLookingAt.BlockStateInfo.class, DebugEntryLookingAt.BlockTagInfo.class})
public abstract class DebugHudMixin {
    @ModifyExpressionValue(
            method = "getInstance(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
            )
    )
    private BlockState goodrock$disguiseDebugTargetAsBedrock(BlockState original) {
        return original.is(ModBlocks.GOODROCK) ? Blocks.BEDROCK.defaultBlockState() : original;
    }
}
