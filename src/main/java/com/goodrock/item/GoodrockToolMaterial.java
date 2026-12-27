package com.goodrock.item;

import com.goodrock.GoodrockConstants;
import com.goodrock.GoodrockMod;
import net.minecraft.item.Item;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

public final class GoodrockToolMaterial {
    public static final TagKey<Item> GOODROCK_REPAIR_TAG =
            TagKey.of(RegistryKeys.ITEM, GoodrockMod.id("goodrock_repair"));

    public static final ToolMaterial INSTANCE = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            GoodrockConstants.PICKAXE_DURABILITY,
            GoodrockConstants.INSTANT_MINING_SPEED,
            GoodrockConstants.PICKAXE_ATTACK_DAMAGE,
            GoodrockConstants.PICKAXE_ENCHANTABILITY,
            GOODROCK_REPAIR_TAG
    );

    private GoodrockToolMaterial() {
    }
}
