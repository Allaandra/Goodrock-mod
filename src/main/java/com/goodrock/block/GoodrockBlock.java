package com.goodrock.block;

import net.minecraft.block.Block;
import net.minecraft.world.explosion.Explosion;

public class GoodrockBlock extends Block {
    public GoodrockBlock(Settings settings) {
        super(settings);
    }

    @Override
    public boolean shouldDropItemsOnExplosion(Explosion explosion) {
        return false;
    }
}
