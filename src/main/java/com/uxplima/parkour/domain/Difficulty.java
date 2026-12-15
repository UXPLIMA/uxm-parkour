package com.uxplima.parkour.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record Difficulty(
        String id, int minForward, int maxForward, int maxSideways, int minRise, int maxRise, List<JumpOffset> jumps) {

    public Difficulty {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(jumps, "jumps");
        if (id.isBlank()) {
            throw new IllegalArgumentException("a difficulty id must not be blank");
        }
        jumps = List.copyOf(jumps);
    }

    public static Difficulty of(String id, int minForward, int maxForward, int maxSideways, int minRise, int maxRise) {
        Objects.requireNonNull(id, "id");
        if (minForward < 1) {
            throw new IllegalArgumentException(id + ": min-forward must be at least 1, got: " + minForward);
        }
        if (maxForward < minForward) {
            throw new IllegalArgumentException(id + ": max-forward must not be below min-forward, got: " + maxForward);
        }
        if (maxSideways < 0) {
            throw new IllegalArgumentException(id + ": max-sideways must not be negative, got: " + maxSideways);
        }
        if (maxRise < minRise) {
            throw new IllegalArgumentException(id + ": max-rise must not be below min-rise, got: " + maxRise);
        }

        List<JumpOffset> candidates = new ArrayList<>();
        for (int rise = minRise; rise <= maxRise; rise++) {
            for (int sideways = -maxSideways; sideways <= maxSideways; sideways++) {
                for (int forward = minForward; forward <= maxForward; forward++) {
                    JumpOffset jump = new JumpOffset(forward, sideways, rise);
                    if (JumpReach.isReachable(jump)) {
                        candidates.add(jump);
                    }
                }
            }
        }
        if (candidates.isEmpty()) {
            throw new IllegalArgumentException(
                    id + ": no jump in this range is reachable; widen forward or raise min-rise");
        }
        return new Difficulty(id, minForward, maxForward, maxSideways, minRise, maxRise, candidates);
    }
}
