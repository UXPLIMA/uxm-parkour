package com.uxplima.parkour.domain;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.uxmlib.board.Board;

public enum BoardKind {
    BEST("best"),
    JUMPS("jumps"),
    RUNS("runs");

    private final String word;

    BoardKind(String word) {
        this.word = word;
    }

    public Board board() {
        return switch (this) {
            case BEST -> Boards.BEST;
            case JUMPS -> Boards.JUMPS;
            case RUNS -> Boards.RUNS;
        };
    }

    public String word() {
        return word;
    }

    public long contribution(int jumps) {
        if (jumps < 1) {
            return 0;
        }
        return this == RUNS ? 1 : jumps;
    }

    public static Optional<BoardKind> byWord(String word) {
        Objects.requireNonNull(word, "word");
        return Arrays.stream(values()).filter(kind -> kind.word().equals(word)).findFirst();
    }

    private static final class Boards {

        static final Board BEST = Board.record("best");
        static final Board JUMPS = Board.counter("jumps");
        static final Board RUNS = Board.counter("runs");

        private Boards() {}
    }
}
