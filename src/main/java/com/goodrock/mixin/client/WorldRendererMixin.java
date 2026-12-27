package com.goodrock.mixin.client;

import com.goodrock.registry.ModBlocks;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @Shadow
    @Nullable
    private ClientWorld world;

    @Inject(method = "setBlockBreakingInfo", at = @At("HEAD"), cancellable = true)
    private void goodrock$hideBreakingCracks(int entityId, BlockPos pos, int stage, CallbackInfo ci) {
        if (stage >= 0 && stage < 10 && this.world != null && this.world.getBlockState(pos).isOf(ModBlocks.GOODROCK)) {
            ci.cancel();
        }
    }
}
