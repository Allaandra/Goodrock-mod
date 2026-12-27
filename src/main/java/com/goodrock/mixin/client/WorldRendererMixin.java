package com.goodrock.mixin.client;

import com.goodrock.registry.ModBlocks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class WorldRendererMixin {
    @Inject(method = "destroyBlockProgress", at = @At("HEAD"), cancellable = true)
    private void goodrock$hideBreakingCracks(int breakerId, BlockPos pos, int progress, CallbackInfo ci) {
        if (progress >= 0 && progress < 10 && ((ClientLevel) (Object) this).getBlockState(pos).is(ModBlocks.GOODROCK)) {
            ci.cancel();
        }
    }
}
