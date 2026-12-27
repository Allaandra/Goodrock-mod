package com.goodrock.item;

import com.goodrock.GoodrockConstants;
import com.goodrock.registry.ModArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.equipment.EquipmentType;

public class GoodrockArmorItem extends Item {
    public GoodrockArmorItem(EquipmentType type, Settings settings) {
        super(settings
                .armor(ModArmorMaterials.GOODROCK, type)
                .maxDamage(GoodrockConstants.ARMOR_DURABILITY));
    }
}
