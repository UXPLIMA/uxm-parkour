package com.uxplima.parkour.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

public record ArenaDefinition(
        String id,
        String world,
        @Nullable BlockPosition start,
        @Nullable Direction heading,
        @Nullable BlockPosition cornerOne,
        @Nullable BlockPosition cornerTwo,
        String difficulty,
        String theme,
        boolean enabled) {

    public enum Piece {
        START,
        HEADING,
        CORNER_ONE,
        CORNER_TWO;

        public String id() {
            return switch (this) {
                case START -> "start";
                case HEADING -> "heading";
                case CORNER_ONE -> "corner1";
                case CORNER_TWO -> "corner2";
            };
        }

        public static Optional<Piece> of(String written) {
            Objects.requireNonNull(written, "written");
            String wanted = written.toLowerCase(Locale.ROOT);
            for (Piece piece : values()) {
                if (piece.id().equals(wanted)) {
                    return Optional.of(piece);
                }
            }
            return Optional.empty();
        }
    }

    public enum Fault {
        START_OUTSIDE_BOUNDARY;

        public String id() {
            return "start-outside-boundary";
        }
    }

    public ArenaDefinition {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(difficulty, "difficulty");
        Objects.requireNonNull(theme, "theme");
        if (id.isBlank()) {
            throw new IllegalArgumentException("an arena id must not be blank");
        }
    }

    public static ArenaDefinition empty(String id, String world, String difficulty, String theme) {
        return new ArenaDefinition(id, world, null, null, null, null, difficulty, theme, false);
    }

    public List<Piece> missing() {
        List<Piece> absent = new ArrayList<>();
        if (start == null) {
            absent.add(Piece.START);
        }
        if (heading == null) {
            absent.add(Piece.HEADING);
        }
        if (cornerOne == null) {
            absent.add(Piece.CORNER_ONE);
        }
        if (cornerTwo == null) {
            absent.add(Piece.CORNER_TWO);
        }
        return List.copyOf(absent);
    }

    public boolean isComplete() {
        return missing().isEmpty();
    }

    public Optional<Fault> fault() {
        if (!isComplete()) {
            return Optional.empty();
        }
        try {
            build();
            return Optional.empty();
        } catch (IllegalArgumentException illegal) {
            return Optional.of(Fault.START_OUTSIDE_BOUNDARY);
        }
    }

    public Optional<Arena> arena() {
        if (!isComplete()) {
            return Optional.empty();
        }
        try {
            return Optional.of(build());
        } catch (IllegalArgumentException illegal) {
            return Optional.empty();
        }
    }

    public ArenaDefinition inWorld(String newWorld) {
        Objects.requireNonNull(newWorld, "newWorld");
        if (world.equals(newWorld)) {
            return this;
        }
        return new ArenaDefinition(id, newWorld, null, heading, null, null, difficulty, theme, enabled);
    }

    public ArenaDefinition with(Piece piece, BlockPosition position) {
        Objects.requireNonNull(piece, "piece");
        Objects.requireNonNull(position, "position");
        return switch (piece) {
            case START ->
                new ArenaDefinition(id, world, position, heading, cornerOne, cornerTwo, difficulty, theme, enabled);
            case CORNER_ONE ->
                new ArenaDefinition(id, world, start, heading, position, cornerTwo, difficulty, theme, enabled);
            case CORNER_TWO ->
                new ArenaDefinition(id, world, start, heading, cornerOne, position, difficulty, theme, enabled);
            case HEADING -> throw new IllegalArgumentException("the heading is not a position");
        };
    }

    public ArenaDefinition withHeading(Direction newHeading) {
        Objects.requireNonNull(newHeading, "newHeading");
        return new ArenaDefinition(id, world, start, newHeading, cornerOne, cornerTwo, difficulty, theme, enabled);
    }

    public ArenaDefinition withDifficulty(String newDifficulty) {
        Objects.requireNonNull(newDifficulty, "newDifficulty");
        return new ArenaDefinition(id, world, start, heading, cornerOne, cornerTwo, newDifficulty, theme, enabled);
    }

    public ArenaDefinition withTheme(String newTheme) {
        Objects.requireNonNull(newTheme, "newTheme");
        return new ArenaDefinition(id, world, start, heading, cornerOne, cornerTwo, difficulty, newTheme, enabled);
    }

    public ArenaDefinition enabled(boolean open) {
        return new ArenaDefinition(id, world, start, heading, cornerOne, cornerTwo, difficulty, theme, open);
    }

    public Optional<BlockPosition> position(Piece piece) {
        Objects.requireNonNull(piece, "piece");
        return switch (piece) {
            case START -> Optional.ofNullable(start);
            case CORNER_ONE -> Optional.ofNullable(cornerOne);
            case CORNER_TWO -> Optional.ofNullable(cornerTwo);
            case HEADING -> Optional.empty();
        };
    }

    private Arena build() {
        return new Arena(
                id,
                world,
                Objects.requireNonNull(start),
                Objects.requireNonNull(heading),
                Boundary.between(Objects.requireNonNull(cornerOne), Objects.requireNonNull(cornerTwo)),
                difficulty,
                theme);
    }
}
