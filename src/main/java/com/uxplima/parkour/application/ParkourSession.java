package com.uxplima.parkour.application;

import java.util.Objects;
import java.util.UUID;

import com.uxplima.parkour.domain.Arena;
import com.uxplima.parkour.domain.ParkourCourse;
import com.uxplima.parkour.domain.RunRules;
import com.uxplima.parkour.domain.Theme;

public final class ParkourSession {

    private final UUID player;
    private final Arena arena;
    private final Theme theme;
    private final ParkourCourse course;
    private final RunRules rules;
    private final long startedAtMillis;

    public ParkourSession(
            UUID player, Arena arena, Theme theme, ParkourCourse course, RunRules rules, long startedAtMillis) {
        this.player = Objects.requireNonNull(player, "player");
        this.arena = Objects.requireNonNull(arena, "arena");
        this.theme = Objects.requireNonNull(theme, "theme");
        this.course = Objects.requireNonNull(course, "course");
        this.rules = Objects.requireNonNull(rules, "rules");
        this.startedAtMillis = startedAtMillis;
    }

    public UUID player() {
        return player;
    }

    public Arena arena() {
        return arena;
    }

    public Theme theme() {
        return theme;
    }

    public ParkourCourse course() {
        return course;
    }

    public RunRules rules() {
        return rules;
    }

    public long startedAtMillis() {
        return startedAtMillis;
    }

    public String world() {
        return arena.world();
    }

    public int jumps() {
        return course.jumps();
    }
}
