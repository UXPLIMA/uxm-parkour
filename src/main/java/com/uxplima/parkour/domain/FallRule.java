package com.uxplima.parkour.domain;

import java.util.Objects;

public record FallRule(int maxDrop) {

    public FallRule {
        if (maxDrop < 1) {
            throw new IllegalArgumentException("max-drop must be at least 1, got: " + maxDrop);
        }
    }

    public boolean hasFallen(BlockPosition current, double playerY) {
        Objects.requireNonNull(current, "current");
        return playerY < (double) current.y() - maxDrop;
    }
}
