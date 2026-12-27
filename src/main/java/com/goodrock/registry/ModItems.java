package com.goodrock.registry;

import com.goodrock.GoodrockConstants;
import com.goodrock.GoodrockMod;
import com.goodrock.item.GoodrockArmorItem;
import com.goodrock.item.GoodrockPickaxeItem;
import com.goodrock.item.GoodrockToolMaterial;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.PickaxeItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

import java.util.function.Function;

public final class ModItems {
    public static final Item GOODROCK_PICKAXE = registerItem(
            "goodrock_pickaxe",
            GoodrockPickaxeItem::new,
            new Item.Settings()
                    .maxDamage(GoodrockConstants.PICKAXE_DURABILITY)
                    .attributeModifiers(PickaxeItem.createAttributeModifiers(
                            GoodrockToolMaterial.INSTANCE,
                            GoodrockConstants.PICKAXE_ATTACK_DAMAGE,
                            GoodrockConstants.PICKAXE_ATTACK_SPEED
                    ))
    );

    public static final Item GOODROCK_HELMET = registerArmor("goodrock_helmet", ArmorItem.Type.HELMET);
    public static final Item GOODROCK_CHESTPLATE = registerArmor("goodrock_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final Item GOODROCK_LEGGINGS = registerArmor("goodrock_leggings", ArmorItem.Type.LEGGINGS);
    public static final Item GOODROCK_BOOTS = registerArmor("goodrock_boots", ArmorItem.Type.BOOTS);

    private ModItems() {
    }

    private static Item registerArmor(String name, ArmorItem.Type type) {
        return registerItem(
                name,
                settings -> new GoodrockArmorItem(type, settings),
                new Item.Settings().maxDamage(GoodrockConstants.ARMOR_DURABILITY)
        );
    }

    private static Item registerItem(
            String name,
            Function<Item.Settings, Item> factory,
            Item.Settings settings
    ) {
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, GoodrockMod.id(name));
        // 1.21.2+: attach settings.registryKey(itemKey); 1.21.5+: configure pickaxe via Item.Settings#pickaxe(...)
        return Registry.register(Registries.ITEM, itemKey, factory.apply(settings));
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                .register(entries -> entries.add(GOODROCK_PICKAXE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> {
                    entries.add(GOODROCK_HELMET);
                    entries.add(GOODROCK_CHESTPLATE);
                    entries.add(GOODROCK_LEGGINGS);
                    entries.add(GOODROCK_BOOTS);
                });
    }
}
