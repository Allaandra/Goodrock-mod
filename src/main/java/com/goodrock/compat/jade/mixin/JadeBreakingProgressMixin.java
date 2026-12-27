package com.goodrock.compat.jade.mixin;

import com.goodrock.registry.ModBlocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ui.BoxElement;
import snownee.jade.api.ui.TooltipAnimation;

@Pseudo
@Mixin(targets = "snownee.jade.JadeClient", remap = false)
public abstract class JadeBreakingProgressMixin {
    @Shadow(remap = false)
    private static float progressAlpha;

    @Inject(method = "drawBreakingProgress", at = @At("HEAD"), cancellable = true, remap = false)
    private static void goodrock$hideJadeBreakProgress(
            BoxElement box,
            TooltipAnimation animation,
            DrawContext drawContext,
            Accessor<?> accessor,
            CallbackInfo ci
    ) {
        if (isTargetingGoodrock(accessor)) {
            progressAlpha = 0.0f;
            ci.cancel();
        }
    }

    private static boolean isTargetingGoodrock(Accessor<?> accessor) {
        if (accessor instanceof BlockAccessor blockAccessor
                && blockAccessor.getLevel() != null
                && blockAccessor.getLevel().getBlockState(blockAccessor.getPosition()).isOf(ModBlocks.GOODROCK)) {
            return true;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        return client.world != null
                && client.crosshairTarget instanceof BlockHitResult hit
                && client.world.getBlockState(hit.getBlockPos()).isOf(ModBlocks.GOODROCK);
    }
}
