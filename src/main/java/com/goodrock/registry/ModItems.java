package com.goodrock.registry;

import com.goodrock.GoodrockMod;
import com.goodrock.item.GoodrockArmorItem;
import com.goodrock.item.GoodrockPickaxeItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.equipment.EquipmentType;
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
    );

    public static final Item GOODROCK_HELMET = registerArmor("goodrock_helmet", EquipmentType.HELMET);
    public static final Item GOODROCK_CHESTPLATE = registerArmor("goodrock_chestplate", EquipmentType.CHESTPLATE);
    public static final Item GOODROCK_LEGGINGS = registerArmor("goodrock_leggings", EquipmentType.LEGGINGS);
    public static final Item GOODROCK_BOOTS = registerArmor("goodrock_boots", EquipmentType.BOOTS);

    private ModItems() {
    }

    private static Item registerArmor(String name, EquipmentType type) {
        return registerItem(name, settings -> new GoodrockArmorItem(type, settings), new Item.Settings());
    }

    private static Item registerItem(
            String name,
            Function<Item.Settings, Item> factory,
            Item.Settings settings
    ) {
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, GoodrockMod.id(name));
        // 1.21.5+: configure pickaxe via Item.Settings#pickaxe(...)
        return Registry.register(Registries.ITEM, itemKey, factory.apply(settings.registryKey(itemKey)));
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
