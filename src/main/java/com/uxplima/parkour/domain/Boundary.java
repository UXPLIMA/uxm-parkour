package com.uxplima.parkour.domain;

import java.util.Objects;

public record Boundary(BlockPosition min, BlockPosition max) {

    public Boundary {
        Objects.requireNonNull(min, "min");
        Objects.requireNonNull(max, "max");
        if (min.x() > max.x() || min.y() > max.y() || min.z() > max.z()) {
            throw new IllegalArgumentException("min must not exceed max on any axis, got: " + min + " to " + max);
        }
    }

    public static Boundary between(BlockPosition one, BlockPosition other) {
        Objects.requireNonNull(one, "one");
        Objects.requireNonNull(other, "other");
        return new Boundary(
                new BlockPosition(
                        Math.min(one.x(), other.x()), Math.min(one.y(), other.y()), Math.min(one.z(), other.z())),
                new BlockPosition(
                        Math.max(one.x(), other.x()), Math.max(one.y(), other.y()), Math.max(one.z(), other.z())));
    }

    public boolean contains(BlockPosition position) {
        Objects.requireNonNull(position, "position");
        return position.x() >= min.x()
                && position.x() <= max.x()
                && position.y() >= min.y()
                && position.y() <= max.y()
                && position.z() >= min.z()
                && position.z() <= max.z();
    }

    public boolean containsWithHeadroom(BlockPosition position, int headroom) {
        Objects.requireNonNull(position, "position");
        if (headroom < 0) {
            throw new IllegalArgumentException("headroom must not be negative, got: " + headroom);
        }
        return contains(position) && contains(position.plus(0, headroom, 0));
    }
}
