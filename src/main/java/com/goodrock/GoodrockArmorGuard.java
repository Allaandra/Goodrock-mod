package com.goodrock;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks brief post-absorption invulnerability windows so tick-based hazards do not shatter multiple pieces in one burst.
 */
public final class GoodrockArmorGuard {
    private final Map<UUID, Long> graceUntilTick = new ConcurrentHashMap<>();

    public boolean isInGraceWindow(UUID entityId, long worldTick) {
        Long until = graceUntilTick.get(entityId);
        if (until == null) {
            return false;
        }
        if (worldTick < until && until - worldTick <= GoodrockConstants.ARMOR_GRACE_TICKS) {
            return true;
        }
        graceUntilTick.remove(entityId, until);
        return false;
    }

    public void activateGraceWindow(UUID entityId, long worldTick) {
        graceUntilTick.put(entityId, worldTick + GoodrockConstants.ARMOR_GRACE_TICKS);
    }

    public void clear(UUID entityId) {
        graceUntilTick.remove(entityId);
    }

    public void clearAll() {
        graceUntilTick.clear();
    }
}
