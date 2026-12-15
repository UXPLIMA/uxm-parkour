package com.uxplima.parkour.domain;

import java.util.Objects;

public final class JumpReach {

    public static final int HEADROOM = 2;

    public static final int MAXIMUM_RISE = 1;

    private static final long MINIMUM_DISTANCE_SQUARED = 4L;

    private JumpReach() {}

    public static long maximumDistanceSquared(int rise) {
        if (rise > MAXIMUM_RISE) {
            return -1L;
        }
        return switch (rise) {
            case 1 -> 9L;
            case 0 -> 16L;
            case -1 -> 25L;
            default -> 36L;
        };
    }

    public static boolean isReachable(BlockPosition from, BlockPosition to) {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        return isReachable(to.rise(from), from.horizontalDistanceSquared(to));
    }

    public static boolean isReachable(JumpOffset jump) {
        Objects.requireNonNull(jump, "jump");
        return isReachable(jump.rise(), jump.horizontalDistanceSquared());
    }

    private static boolean isReachable(int rise, long distanceSquared) {
        long limit = maximumDistanceSquared(rise);
        if (limit < 0L) {
            return false;
        }
        return distanceSquared >= MINIMUM_DISTANCE_SQUARED && distanceSquared <= limit;
    }
}
