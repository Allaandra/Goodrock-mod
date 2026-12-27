package com.goodrock.mixin.client;

import com.goodrock.registry.ModBlocks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.hud.debug.LookingAtBlockDebugHudEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LookingAtBlockDebugHudEntry.class)
public abstract class DebugHudMixin {
    @ModifyExpressionValue(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"
            )
    )
    private BlockState goodrock$disguiseDebugTargetAsBedrock(BlockState original) {
        return original.isOf(ModBlocks.GOODROCK) ? Blocks.BEDROCK.getDefaultState() : original;
    }
}
