package com.goodrock.item;

import com.goodrock.registry.ModArmorMaterials;
import net.minecraft.item.ArmorItem;

public class GoodrockArmorItem extends ArmorItem {
    public GoodrockArmorItem(Type type, Settings settings) {
        super(ModArmorMaterials.GOODROCK, type, settings);
    }
}
