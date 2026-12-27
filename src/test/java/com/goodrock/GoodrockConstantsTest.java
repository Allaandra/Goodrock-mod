package com.goodrock;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoodrockConstantsTest {
    @Test
    void preservesSpecGameplayConstants() {
        assertEquals(1.5f, GoodrockConstants.BLOCK_HARDNESS);
        assertEquals(0.0f, GoodrockConstants.BLAST_RESISTANCE);
        assertEquals(1, GoodrockConstants.PICKAXE_DURABILITY);
        assertTrue(GoodrockConstants.INSTANT_MINING_SPEED >= 1_000_000.0f);
        assertEquals(1, GoodrockConstants.ARMOR_DURABILITY);
        assertEquals(0, GoodrockConstants.ARMOR_DEFENSE);
        assertTrue(GoodrockConstants.ARMOR_GRACE_TICKS > 0);
        assertEquals(-64, GoodrockConstants.MIN_BEDROCK_Y);
        assertEquals(-60, GoodrockConstants.MAX_BEDROCK_Y);
        assertEquals(0.30, GoodrockConstants.DEFAULT_REPLACE_CHANCE, 1e-9);
    }
}
