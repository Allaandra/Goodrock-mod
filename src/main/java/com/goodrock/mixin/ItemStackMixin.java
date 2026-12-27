package com.goodrock.mixin;

import com.goodrock.GoodrockConstants;
import com.goodrock.registry.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "isSuitableFor", at = @At("HEAD"), cancellable = true)
    private void goodrock$makePickaxeSuitableForAllBreakable(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.isOf(ModItems.GOODROCK_PICKAXE)) {
            cir.setReturnValue(state.getBlock().getHardness() >= 0.0f);
        }
    }

    @Inject(method = "getMiningSpeedMultiplier", at = @At("HEAD"), cancellable = true)
    private void goodrock$instantMiningSpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.isOf(ModItems.GOODROCK_PICKAXE)) {
            cir.setReturnValue(state.getBlock().getHardness() >= 0.0f ? GoodrockConstants.INSTANT_MINING_SPEED : 1.0f);
        }
    }
}
