package com.goodrock;

import net.fabricmc.api.ClientModInitializer;

public class GoodrockClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Client-side crack suppression and F3 disguise are handled via client mixins.
    }
}
