package com.uxplima.parkour.domain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

import org.jspecify.annotations.Nullable;

public final class ParkourCourse {

    private final Arena arena;
    private final Difficulty difficulty;
    private final Theme theme;
    private final long seed;
    private final Random random;

    private final int[] draw;

    private final Deque<CourseBlock> live = new ArrayDeque<>();

    private final Map<BlockPosition, Integer> indexOf = new HashMap<>();

    private int firstIndex;
    private int currentIndex;
    private BlockPosition current;
    private CourseBlock newest;
    private Direction heading;
    private boolean exhausted;

    private ParkourCourse(Arena arena, Difficulty difficulty, Theme theme, long seed) {
        this.arena = Objects.requireNonNull(arena, "arena");
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        this.theme = Objects.requireNonNull(theme, "theme");
        this.seed = seed;
        this.random = new Random(seed);
        this.draw = new int[difficulty.jumps().size()];
        for (int i = 0; i < draw.length; i++) {
            draw[i] = i;
        }
        this.heading = arena.heading();
        this.newest = new CourseBlock(arena.start(), theme.materialAt(random));
        this.current = arena.start();
        live.addLast(newest);
        indexOf.put(newest.position(), 0);
    }

    public static ParkourCourse begin(Arena arena, Difficulty difficulty, Theme theme, long seed) {
        return new ParkourCourse(arena, difficulty, theme, seed);
    }

    public long seed() {
        return seed;
    }

    public Direction heading() {
        return heading;
    }

    public BlockPosition currentBlock() {
        return current;
    }

    public int jumps() {
        return currentIndex;
    }

    public int blocksAhead() {
        return lastIndex() - currentIndex;
    }

    public boolean isExhausted() {
        return exhausted;
    }

    public List<CourseBlock> liveBlocks() {
        return List.copyOf(live);
    }

    public List<CourseBlock> extend(int blocksAhead) {
        if (blocksAhead < 1) {
            throw new IllegalArgumentException("blocks-ahead must be at least 1, got: " + blocksAhead);
        }
        List<CourseBlock> added = new ArrayList<>();
        while (!exhausted && lastIndex() - currentIndex < blocksAhead) {
            CourseBlock next = generate();
            if (next == null) {
                exhausted = true;
                break;
            }
            live.addLast(next);
            indexOf.put(next.position(), lastIndex());
            newest = next;
            added.add(next);
        }
        return List.copyOf(added);
    }

    public List<CourseBlock> retire(int blocksBehind) {
        if (blocksBehind < 0) {
            throw new IllegalArgumentException("blocks-behind must not be negative, got: " + blocksBehind);
        }
        List<CourseBlock> removed = new ArrayList<>();
        while (currentIndex - firstIndex > blocksBehind) {
            CourseBlock oldest = live.removeFirst();
            indexOf.remove(oldest.position());
            firstIndex++;
            removed.add(oldest);
        }
        return List.copyOf(removed);
    }

    public Landing land(BlockPosition standingOn) {
        Objects.requireNonNull(standingOn, "standingOn");
        Integer index = indexOf.get(standingOn);
        if (index == null) {
            return new Landing.OffCourse();
        }
        if (index <= currentIndex) {
            return new Landing.Unchanged(currentIndex);
        }
        currentIndex = index;
        current = standingOn;
        return new Landing.Advanced(currentIndex);
    }

    public sealed interface Landing {

        record OffCourse() implements Landing {}

        record Unchanged(int jumps) implements Landing {}

        record Advanced(int jumps) implements Landing {}
    }

    private int lastIndex() {
        return firstIndex + live.size() - 1;
    }

    private @Nullable CourseBlock generate() {
        BlockPosition from = newest.position();

        for (Direction candidateHeading : List.of(heading, heading.right(), heading.left(), heading.back())) {
            @Nullable BlockPosition landing = landingIn(candidateHeading, from);
            if (landing != null) {
                heading = candidateHeading;
                return new CourseBlock(landing, theme.materialAt(random));
            }
        }
        return null;
    }

    private @Nullable BlockPosition landingIn(Direction candidateHeading, BlockPosition from) {
        List<JumpOffset> jumps = difficulty.jumps();
        for (int taken = 0; taken < draw.length; taken++) {
            int pick = taken + random.nextInt(draw.length - taken);
            int index = draw[pick];
            draw[pick] = draw[taken];
            draw[taken] = index;

            BlockPosition candidate = candidateHeading.apply(from, jumps.get(index));
            if (isAcceptable(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isAcceptable(BlockPosition candidate) {
        if (!arena.boundary().containsWithHeadroom(candidate, JumpReach.HEADROOM)) {
            return false;
        }
        for (int dy = -JumpReach.HEADROOM; dy <= JumpReach.HEADROOM; dy++) {
            if (indexOf.containsKey(candidate.plus(0, dy, 0))) {
                return false;
            }
        }
        return true;
    }
}
