package com.goodrock;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoodrockVoidTrackerTest {
    private static final String OVERWORLD = "minecraft:overworld";
    private static final String NETHER = "minecraft:the_nether";
    private static final int OVERWORLD_BOTTOM_Y = -64;

    @Test
    void triggersOnceWhenFallingIntoVoidWithinWindow() {
        GoodrockVoidTracker tracker = new GoodrockVoidTracker();
        UUID playerId = UUID.randomUUID();

        tracker.recordBreak(playerId, OVERWORLD, 1000L);
        assertFalse(tracker.isEmpty());

        assertFalse(tracker.checkVoidFall(playerId, OVERWORLD, 1020L, -64.0, OVERWORLD_BOTTOM_Y, false));
        assertFalse(tracker.checkVoidFall(playerId, OVERWORLD, 1030L, -66.0, OVERWORLD_BOTTOM_Y, false));
        assertTrue(tracker.checkVoidFall(playerId, OVERWORLD, 1040L, -66.1, OVERWORLD_BOTTOM_Y, false));

        // Subsequent checks must not re-trigger once consumed
        assertFalse(tracker.checkVoidFall(playerId, OVERWORLD, 1041L, -70.0, OVERWORLD_BOTTOM_Y, false));
        assertTrue(tracker.isEmpty());
    }

    @Test
    void doesNotTriggerForSpectatorsOrOtherDimensions() {
        GoodrockVoidTracker tracker = new GoodrockVoidTracker();
        UUID playerId = UUID.randomUUID();

        tracker.recordBreak(playerId, OVERWORLD, 500L);
        assertFalse(tracker.checkVoidFall(playerId, OVERWORLD, 510L, -80.0, OVERWORLD_BOTTOM_Y, true));
        assertFalse(tracker.checkVoidFall(playerId, NETHER, 510L, -80.0, OVERWORLD_BOTTOM_Y, false));
        assertFalse(tracker.isEmpty());
    }

    @Test
    void expiresAfterTimeWindow() {
        GoodrockVoidTracker tracker = new GoodrockVoidTracker();
        UUID playerId = UUID.randomUUID();

        tracker.recordBreak(playerId, OVERWORLD, 100L);
        long expiredTick = 100L + GoodrockConstants.VOID_ADVANCEMENT_WINDOW_TICKS + 1L;
        assertFalse(tracker.checkVoidFall(playerId, OVERWORLD, expiredTick, -80.0, OVERWORLD_BOTTOM_Y, false));
        assertTrue(tracker.isEmpty());
    }

    @Test
    void clearsSingleAndAllEntries() {
        GoodrockVoidTracker tracker = new GoodrockVoidTracker();
        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();

        tracker.recordBreak(p1, OVERWORLD, 10L);
        tracker.recordBreak(p2, OVERWORLD, 20L);
        tracker.clear(p1);
        assertFalse(tracker.checkVoidFall(p1, OVERWORLD, 30L, -80.0, OVERWORLD_BOTTOM_Y, false));
        assertFalse(tracker.isEmpty());

        tracker.clearAll();
        assertTrue(tracker.isEmpty());
    }
}
