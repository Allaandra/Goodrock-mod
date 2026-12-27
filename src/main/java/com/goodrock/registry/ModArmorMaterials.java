package com.goodrock.registry;

import com.goodrock.GoodrockConstants;
import com.goodrock.GoodrockMod;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;

import java.util.List;
import java.util.Map;

public final class ModArmorMaterials {
    public static final RegistryEntry<ArmorMaterial> GOODROCK = Registry.registerReference(
            Registries.ARMOR_MATERIAL,
            GoodrockMod.id("goodrock"),
            new ArmorMaterial(
                    Map.of(
                            ArmorItem.Type.HELMET, GoodrockConstants.ARMOR_DEFENSE,
                            ArmorItem.Type.CHESTPLATE, GoodrockConstants.ARMOR_DEFENSE,
                            ArmorItem.Type.LEGGINGS, GoodrockConstants.ARMOR_DEFENSE,
                            ArmorItem.Type.BOOTS, GoodrockConstants.ARMOR_DEFENSE
                    ),
                    GoodrockConstants.ARMOR_ENCHANTABILITY,
                    SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
                    () -> Ingredient.ofItems(ModBlocks.GOODROCK),
                    List.of(new ArmorMaterial.Layer(GoodrockMod.id("goodrock"))),
                    0.0f,
                    0.0f
            )
    );

    private ModArmorMaterials() {
    }

    public static void register() {
        // Ensures static registration during mod initialization.
    }
}
