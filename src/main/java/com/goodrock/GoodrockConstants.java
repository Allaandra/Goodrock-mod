package com.goodrock;

/**
 * Pure Java gameplay constants shared across registries, mixins, config, and unit tests.
 */
public final class GoodrockConstants {
    public static final float BLOCK_HARDNESS = 1.5f;
    public static final float BLAST_RESISTANCE = 0.0f;

    public static final int PICKAXE_DURABILITY = 1;
    public static final float INSTANT_MINING_SPEED = 1_000_000.0f;
    public static final float PICKAXE_ATTACK_DAMAGE = 1.0f;
    public static final float PICKAXE_ATTACK_SPEED = -2.8f;
    public static final int PICKAXE_ENCHANTABILITY = 15;

    public static final int ARMOR_DURABILITY = 1;
    public static final int ARMOR_DEFENSE = 0;
    public static final int ARMOR_ENCHANTABILITY = 15;
    public static final long ARMOR_GRACE_TICKS = 10L;

    public static final int MIN_BEDROCK_Y = -64;
    public static final int MAX_BEDROCK_Y = -60;
    public static final double DEFAULT_REPLACE_CHANCE = 0.30;

    public static final long VOID_ADVANCEMENT_WINDOW_TICKS = 1200L;
    public static final double VOID_FALL_MARGIN_BLOCKS = 2.0;

    private GoodrockConstants() {
    }
}
