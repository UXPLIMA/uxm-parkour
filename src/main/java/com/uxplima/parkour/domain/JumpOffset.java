package com.uxplima.parkour.domain;

public record JumpOffset(int forward, int sideways, int rise) {

    public JumpOffset {
        if (forward < 1) {
            throw new IllegalArgumentException("forward must be at least 1, got: " + forward);
        }
    }

    public long horizontalDistanceSquared() {
        long f = forward;
        long s = sideways;
        return f * f + s * s;
    }
}
