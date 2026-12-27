package com.goodrock.block;

import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Block;

public class GoodrockBlock extends Block {
    public GoodrockBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }
}
