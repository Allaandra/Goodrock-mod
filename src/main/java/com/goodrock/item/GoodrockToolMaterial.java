package com.goodrock.item;

import com.goodrock.GoodrockConstants;
import com.goodrock.GoodrockMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public final class GoodrockToolMaterial {
    public static final TagKey<Item> GOODROCK_REPAIR_TAG =
            TagKey.create(Registries.ITEM, GoodrockMod.id("goodrock_repair"));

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
