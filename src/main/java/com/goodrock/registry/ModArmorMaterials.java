package com.goodrock.registry;

import com.goodrock.GoodrockConstants;
import com.goodrock.GoodrockMod;
import com.goodrock.item.GoodrockToolMaterial;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

public final class ModArmorMaterials {
    public static final ResourceKey<EquipmentAsset> GOODROCK_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, GoodrockMod.id("goodrock"));

    public static final ArmorMaterial GOODROCK = new ArmorMaterial(
            GoodrockConstants.ARMOR_DURABILITY,
            Map.of(
                    ArmorType.HELMET, GoodrockConstants.ARMOR_DEFENSE,
                    ArmorType.CHESTPLATE, GoodrockConstants.ARMOR_DEFENSE,
                    ArmorType.LEGGINGS, GoodrockConstants.ARMOR_DEFENSE,
                    ArmorType.BOOTS, GoodrockConstants.ARMOR_DEFENSE
            ),
            GoodrockConstants.ARMOR_ENCHANTABILITY,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            0.0f,
            0.0f,
            GoodrockToolMaterial.GOODROCK_REPAIR_TAG,
            GOODROCK_ASSET
    );

    private ModArmorMaterials() {
    }

    public static void register() {
        // Ensures static initialization order.
    }
}
