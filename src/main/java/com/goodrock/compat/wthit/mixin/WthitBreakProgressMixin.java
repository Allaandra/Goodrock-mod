package com.goodrock.compat.wthit.mixin;

import com.goodrock.registry.ModBlocks;
import mcp.mobius.waila.api.IPluginConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mcp.mobius.waila.plugin.vanilla.provider.BreakProgressProvider", remap = false)
public abstract class WthitBreakProgressMixin {
    @Shadow(remap = false)
    private boolean wasBreaking;

    @Shadow(remap = false)
    private float targetProgress;

    @Shadow(remap = false)
    private float lastProgress;

    @Shadow(remap = false)
    private boolean fadeFinish;

    @Shadow(remap = false)
    private int fadeTicks;

    @Shadow(remap = false)
    private float fade;

    @Inject(method = "onTick", at = @At("HEAD"), cancellable = true, remap = false)
    private void goodrock$hideWthitBreakProgress(IPluginConfig config, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null
                && client.crosshairTarget instanceof BlockHitResult hit
                && client.world.getBlockState(hit.getBlockPos()).isOf(ModBlocks.GOODROCK)) {
            this.wasBreaking = false;
            this.targetProgress = 0.0f;
            this.lastProgress = 0.0f;
            this.fadeFinish = false;
            this.fadeTicks = 0;
            this.fade = 0.0f;
            ci.cancel();
        }
    }
}
