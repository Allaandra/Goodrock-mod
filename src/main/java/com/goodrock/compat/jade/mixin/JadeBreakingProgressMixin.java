package com.goodrock.compat.jade.mixin;

import com.goodrock.registry.ModBlocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ui.BoxProgress;
import snownee.jade.api.ui.IBoxElement;

@Pseudo
@Mixin(targets = "snownee.jade.addon.vanilla.BreakingProgressProvider", remap = false)
public abstract class JadeBreakingProgressMixin {
    @Shadow(remap = false)
    private float progressAlpha;

    @Inject(method = "getProgress", at = @At("HEAD"), cancellable = true, remap = false)
    private void goodrock$hideJadeBreakProgress(
            IBoxElement box,
            Accessor<?> accessor,
            float partialTicks,
            CallbackInfoReturnable<BoxProgress> cir
    ) {
        if (isTargetingGoodrock(accessor)) {
            this.progressAlpha = 0.0f;
            cir.setReturnValue(null);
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
