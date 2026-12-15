package com.uxplima.parkour.domain;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public record Milestones(Map<Integer, Milestone> byJumps) {

    public static final Milestones NONE = new Milestones(Map.of());

    public Milestones {
        Objects.requireNonNull(byJumps, "byJumps");
        byJumps = Map.copyOf(byJumps);
    }

    public static Milestones of(List<Milestone> milestones) {
        Objects.requireNonNull(milestones, "milestones");
        Map<Integer, Milestone> indexed;
        try {
            indexed = milestones.stream().collect(Collectors.toUnmodifiableMap(Milestone::jumps, Function.identity()));
        } catch (IllegalStateException duplicate) {
            throw new IllegalArgumentException("two milestones fire on the same jump count", duplicate);
        }
        return new Milestones(indexed);
    }

    public Optional<Milestone> reachedAt(int jumps) {
        return Optional.ofNullable(byJumps.get(jumps));
    }
}
