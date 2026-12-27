package com.goodrock.item;

import com.goodrock.GoodrockConstants;
import com.goodrock.registry.ModArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;

public class GoodrockArmorItem extends Item {
    public GoodrockArmorItem(ArmorType type, Properties properties) {
        super(properties
                .humanoidArmor(ModArmorMaterials.GOODROCK, type)
                .durability(GoodrockConstants.ARMOR_DURABILITY));
    }
}
