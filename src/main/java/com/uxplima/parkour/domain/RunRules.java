package com.uxplima.parkour.domain;

import java.util.Objects;

public record RunRules(int blocksAhead, int blocksBehind, FallRule fall, Milestones milestones) {

    public RunRules {
        Objects.requireNonNull(fall, "fall");
        Objects.requireNonNull(milestones, "milestones");
        if (blocksAhead < 1) {
            throw new IllegalArgumentException("blocks-ahead must be at least 1, got: " + blocksAhead);
        }
        if (blocksBehind < 0) {
            throw new IllegalArgumentException("blocks-behind must not be negative, got: " + blocksBehind);
        }
    }
}
