package com.goodrock.item;

import com.goodrock.GoodrockConstants;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GoodrockPickaxeItem extends PickaxeItem {
    public GoodrockPickaxeItem(Settings settings) {
        super(
                GoodrockToolMaterial.INSTANCE,
                GoodrockConstants.PICKAXE_ATTACK_DAMAGE,
                GoodrockConstants.PICKAXE_ATTACK_SPEED,
                settings
        );
    }

    @Override
    public boolean isCorrectForDrops(ItemStack stack, BlockState state) {
        return state.getBlock().getHardness() >= 0.0f;
    }

    @Override
    public float getMiningSpeed(ItemStack stack, BlockState state) {
        return state.getBlock().getHardness() >= 0.0f ? GoodrockConstants.INSTANT_MINING_SPEED : 1.0f;
    }

    @Override
    public boolean postMine(ItemStack stack, World world, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!world.isClient && state.getHardness(world, pos) >= 0.0f) {
            stack.damage(1, miner, EquipmentSlot.MAINHAND);
        }
        return true;
    }
}
