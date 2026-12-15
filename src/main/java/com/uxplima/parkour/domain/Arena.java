package com.uxplima.parkour.domain;

import java.util.Objects;

public record Arena(
        String name,
        String world,
        BlockPosition start,
        Direction heading,
        Boundary boundary,
        String difficulty,
        String theme) {

    public Arena {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(heading, "heading");
        Objects.requireNonNull(boundary, "boundary");
        Objects.requireNonNull(difficulty, "difficulty");
        Objects.requireNonNull(theme, "theme");
        if (name.isBlank()) {
            throw new IllegalArgumentException("an arena name must not be blank");
        }
        if (!boundary.containsWithHeadroom(start, JumpReach.HEADROOM)) {
            throw new IllegalArgumentException(
                    name + ": the start block and the space above it must be inside the boundary, got: " + start);
        }
    }
}
