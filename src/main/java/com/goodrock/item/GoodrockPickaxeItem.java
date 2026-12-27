package com.goodrock.item;

import com.goodrock.GoodrockConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class GoodrockPickaxeItem extends Item {
    public GoodrockPickaxeItem(Properties properties) {
        super(properties
                .pickaxe(
                        GoodrockToolMaterial.INSTANCE,
                        GoodrockConstants.PICKAXE_ATTACK_DAMAGE,
                        GoodrockConstants.PICKAXE_ATTACK_SPEED
                )
                .durability(GoodrockConstants.PICKAXE_DURABILITY));
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return state.getBlock().defaultDestroyTime() >= 0.0f;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return state.getBlock().defaultDestroyTime() >= 0.0f ? GoodrockConstants.INSTANT_MINING_SPEED : 1.0f;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) >= 0.0f) {
            stack.hurtAndBreak(1, miner, EquipmentSlot.MAINHAND);
        }
        return true;
    }
}
