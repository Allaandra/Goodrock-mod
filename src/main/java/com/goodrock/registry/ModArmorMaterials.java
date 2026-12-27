package com.goodrock.registry;

import com.goodrock.GoodrockConstants;
import com.goodrock.GoodrockMod;
import com.goodrock.item.GoodrockToolMaterial;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.sound.SoundEvents;

import java.util.Map;

public final class ModArmorMaterials {
    public static final RegistryKey<EquipmentAsset> GOODROCK_ASSET =
            RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY, GoodrockMod.id("goodrock"));

    public static final ArmorMaterial GOODROCK = new ArmorMaterial(
            GoodrockConstants.ARMOR_DURABILITY,
            Map.of(
                    EquipmentType.HELMET, GoodrockConstants.ARMOR_DEFENSE,
                    EquipmentType.CHESTPLATE, GoodrockConstants.ARMOR_DEFENSE,
                    EquipmentType.LEGGINGS, GoodrockConstants.ARMOR_DEFENSE,
                    EquipmentType.BOOTS, GoodrockConstants.ARMOR_DEFENSE
            ),
            GoodrockConstants.ARMOR_ENCHANTABILITY,
            SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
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
