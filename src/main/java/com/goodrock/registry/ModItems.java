package com.goodrock.registry;

import com.goodrock.GoodrockMod;
import com.goodrock.item.GoodrockArmorItem;
import com.goodrock.item.GoodrockPickaxeItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.function.Function;

public final class ModItems {
    public static final Item GOODROCK_PICKAXE = registerItem(
            "goodrock_pickaxe",
            GoodrockPickaxeItem::new,
            new Item.Properties()
    );

    public static final Item GOODROCK_HELMET = registerArmor("goodrock_helmet", ArmorType.HELMET);
    public static final Item GOODROCK_CHESTPLATE = registerArmor("goodrock_chestplate", ArmorType.CHESTPLATE);
    public static final Item GOODROCK_LEGGINGS = registerArmor("goodrock_leggings", ArmorType.LEGGINGS);
    public static final Item GOODROCK_BOOTS = registerArmor("goodrock_boots", ArmorType.BOOTS);

    private ModItems() {
    }

    private static Item registerArmor(String name, ArmorType type) {
        return registerItem(name, properties -> new GoodrockArmorItem(type, properties), new Item.Properties());
    }

    private static Item registerItem(
            String name,
            Function<Item.Properties, Item> factory,
            Item.Properties properties
    ) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, GoodrockMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, itemKey, factory.apply(properties.setId(itemKey)));
    }

    public static void register() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> output.accept(GOODROCK_PICKAXE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(output -> {
                    output.accept(GOODROCK_HELMET);
                    output.accept(GOODROCK_CHESTPLATE);
                    output.accept(GOODROCK_LEGGINGS);
                    output.accept(GOODROCK_BOOTS);
                });
    }
}
