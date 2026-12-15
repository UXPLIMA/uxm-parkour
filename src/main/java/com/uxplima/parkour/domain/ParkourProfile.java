package com.uxplima.parkour.domain;

import java.util.Objects;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

public record ParkourProfile(
        PlayerStats stats,
        @Nullable String name,
        @Nullable String theme,
        @Nullable String difficulty) {

    public ParkourProfile {
        Objects.requireNonNull(stats, "stats");
    }

    public static ParkourProfile empty(UUID player) {
        return new ParkourProfile(PlayerStats.empty(player), null, null, null);
    }

    public UUID player() {
        return stats.player();
    }

    public ParkourProfile afterRun(int jumps) {
        return new ParkourProfile(stats.afterRun(jumps), name, theme, difficulty);
    }

    public ParkourProfile named(String joinedAs) {
        Objects.requireNonNull(joinedAs, "joinedAs");
        return new ParkourProfile(stats, joinedAs, theme, difficulty);
    }

    public ParkourProfile withoutStats() {
        return new ParkourProfile(PlayerStats.empty(stats.player()), name, theme, difficulty);
    }

    public ParkourProfile withTheme(@Nullable String chosen) {
        return new ParkourProfile(stats, name, chosen, difficulty);
    }

    public ParkourProfile withDifficulty(@Nullable String chosen) {
        return new ParkourProfile(stats, name, theme, chosen);
    }
}
