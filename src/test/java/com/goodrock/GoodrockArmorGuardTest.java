package com.goodrock;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoodrockArmorGuardTest {
    @Test
    void activatesGraceWindowAndExpiresAfterConfiguredTicks() {
        GoodrockArmorGuard guard = new GoodrockArmorGuard();
        UUID entityId = UUID.randomUUID();

        assertFalse(guard.isInGraceWindow(entityId, 100L));

        guard.activateGraceWindow(entityId, 100L);
        assertTrue(guard.isInGraceWindow(entityId, 100L));
        assertTrue(guard.isInGraceWindow(entityId, 100L + GoodrockConstants.ARMOR_GRACE_TICKS - 1L));
        assertFalse(guard.isInGraceWindow(entityId, 100L + GoodrockConstants.ARMOR_GRACE_TICKS));
    }

    @Test
    void handlesBackwardsTickJumpSafely() {
        GoodrockArmorGuard guard = new GoodrockArmorGuard();
        UUID entityId = UUID.randomUUID();

        guard.activateGraceWindow(entityId, 500L);
        assertFalse(guard.isInGraceWindow(entityId, 490L));
        // Stale entry should also be evicted
        assertFalse(guard.isInGraceWindow(entityId, 505L));
    }

    @Test
    void clearsSingleAndAllEntries() {
        GoodrockArmorGuard guard = new GoodrockArmorGuard();
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        guard.activateGraceWindow(id1, 100L);
        guard.activateGraceWindow(id2, 100L);

        guard.clear(id1);
        assertFalse(guard.isInGraceWindow(id1, 102L));
        assertTrue(guard.isInGraceWindow(id2, 102L));

        guard.clearAll();
        assertFalse(guard.isInGraceWindow(id2, 102L));
    }
}
