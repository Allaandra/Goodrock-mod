package com.goodrock.item;

import com.goodrock.GoodrockConstants;
import com.goodrock.registry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

public final class GoodrockToolMaterial implements ToolMaterial {
    public static final GoodrockToolMaterial INSTANCE = new GoodrockToolMaterial();

    private GoodrockToolMaterial() {
    }

    @Override
    public int getDurability() {
        return GoodrockConstants.PICKAXE_DURABILITY;
    }

    @Override
    public float getMiningSpeedMultiplier() {
        return GoodrockConstants.INSTANT_MINING_SPEED;
    }

    @Override
    public float getAttackDamage() {
        return GoodrockConstants.PICKAXE_ATTACK_DAMAGE;
    }

    @Override
    public TagKey<Block> getInverseTag() {
        return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
    }

    @Override
    public int getEnchantability() {
        return GoodrockConstants.PICKAXE_ENCHANTABILITY;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.ofItems(ModBlocks.GOODROCK);
    }
}
