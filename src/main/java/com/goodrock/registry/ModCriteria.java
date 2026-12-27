package com.goodrock.registry;

import com.goodrock.GoodrockMod;
import com.goodrock.criterion.FellThroughGoodrockCriterion;
import com.goodrock.criterion.GoodrockBrokenCriterion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModCriteria {
    public static final GoodrockBrokenCriterion BROKE_GOODROCK = Registry.register(
            Registries.CRITERION,
            GoodrockMod.id("broke_goodrock"),
            new GoodrockBrokenCriterion()
    );

    public static final FellThroughGoodrockCriterion FELL_THROUGH_GOODROCK = Registry.register(
            Registries.CRITERION,
            GoodrockMod.id("fell_through_goodrock"),
            new FellThroughGoodrockCriterion()
    );

    private ModCriteria() {
    }

    public static void register() {
        // Ensures class loading and static registration.
    }
}
