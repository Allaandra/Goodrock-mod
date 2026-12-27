package com.goodrock.compat.wthit;

import com.goodrock.block.GoodrockBlock;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IWailaClientPlugin;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class GoodrockWthitPlugin implements IWailaClientPlugin {
    @Override
    public void register(IClientRegistrar registrar) {
        registrar.override(GoodrockOverrideProvider.INSTANCE, GoodrockBlock.class);
    }

    private enum GoodrockOverrideProvider implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public @Nullable BlockState getOverride(IBlockAccessor accessor, IPluginConfig config) {
            return Blocks.BEDROCK.defaultBlockState();
        }
    }
}
