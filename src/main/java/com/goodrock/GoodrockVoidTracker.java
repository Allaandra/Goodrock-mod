package com.goodrock;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks players who recently broke Goodrock to detect falling out of the world into the void.
 */
public final class GoodrockVoidTracker {
    private final Map<UUID, BreakRecord> recentBreaks = new ConcurrentHashMap<>();

    public void recordBreak(UUID playerId, String dimensionId, long worldTick) {
        recentBreaks.put(playerId, new BreakRecord(dimensionId, worldTick));
    }

    public boolean checkVoidFall(
            UUID playerId,
            String dimensionId,
            long worldTick,
            double playerY,
            int worldBottomY,
            boolean isSpectator
    ) {
        BreakRecord record = recentBreaks.get(playerId);
        if (record == null) {
            return false;
        }
        if (worldTick < record.tick() || worldTick - record.tick() > GoodrockConstants.VOID_ADVANCEMENT_WINDOW_TICKS) {
            recentBreaks.remove(playerId, record);
            return false;
        }
        if (isSpectator || !record.dimensionId().equals(dimensionId)) {
            return false;
        }
        if (playerY < worldBottomY - GoodrockConstants.VOID_FALL_MARGIN_BLOCKS) {
            recentBreaks.remove(playerId, record);
            return true;
        }
        return false;
    }

    public boolean isEmpty() {
        return recentBreaks.isEmpty();
    }

    public void clear(UUID playerId) {
        recentBreaks.remove(playerId);
    }

    public void clearAll() {
        recentBreaks.clear();
    }

    private record BreakRecord(String dimensionId, long tick) {
    }
}
