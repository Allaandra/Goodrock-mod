package com.goodrock.registry;

import com.goodrock.GoodrockConstants;
import com.goodrock.GoodrockMod;
import com.goodrock.block.GoodrockBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

import java.util.function.Function;

public final class ModBlocks {
    public static final Block GOODROCK = registerBlock(
            "goodrock",
            GoodrockBlock::new,
            AbstractBlock.Settings.create()
                    .mapColor(MapColor.STONE_GRAY)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(GoodrockConstants.BLOCK_HARDNESS, GoodrockConstants.BLAST_RESISTANCE)
                    .sounds(BlockSoundGroup.STONE)
                    .allowsSpawning((state, world, pos, type) -> false)
                    .pistonBehavior(PistonBehavior.BLOCK)
    );

    private ModBlocks() {
    }

    private static Block registerBlock(
            String name,
            Function<AbstractBlock.Settings, Block> factory,
            AbstractBlock.Settings settings
    ) {
        Identifier id = GoodrockMod.id(name);
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        // 1.21.2+: attach settings.registryKey(blockKey) and new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey()
        Block block = Registry.register(Registries.BLOCK, blockKey, factory.apply(settings));
        Registry.register(Registries.ITEM, itemKey, new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS)
                .register(entries -> entries.add(GOODROCK));
    }
}
