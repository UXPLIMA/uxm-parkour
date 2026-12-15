package com.uxplima.parkour.domain;

import java.util.Objects;
import java.util.UUID;

public record PlayerStats(UUID player, int bestRun, long totalJumps, int totalRuns) {

    public PlayerStats {
        Objects.requireNonNull(player, "player");
        if (bestRun < 0) {
            throw new IllegalArgumentException("best-run must not be negative, got: " + bestRun);
        }
        if (totalJumps < 0L) {
            throw new IllegalArgumentException("total-jumps must not be negative, got: " + totalJumps);
        }
        if (totalRuns < 0) {
            throw new IllegalArgumentException("total-runs must not be negative, got: " + totalRuns);
        }
    }

    public static PlayerStats empty(UUID player) {
        return new PlayerStats(player, 0, 0L, 0);
    }

    public PlayerStats afterRun(int jumps) {
        if (jumps < 0) {
            throw new IllegalArgumentException("jumps must not be negative, got: " + jumps);
        }
        return new PlayerStats(player, Math.max(bestRun, jumps), totalJumps + jumps, totalRuns + 1);
    }
}
