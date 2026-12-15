package com.uxplima.parkour.application;

import java.util.Objects;
import java.util.UUID;

import com.uxplima.parkour.domain.BoardKind;
import com.uxplima.uxmlib.board.Board;

public final class RunBoards {

    @FunctionalInterface
    public interface Counter {
        void add(UUID player, Board board, long amount);
    }

    private final Counter counter;

    public RunBoards(Counter counter) {
        this.counter = Objects.requireNonNull(counter, "counter");
    }

    public void runEnded(UUID player, int jumps) {
        Objects.requireNonNull(player, "player");
        for (BoardKind kind : BoardKind.values()) {
            long amount = kind.contribution(jumps);
            if (amount > 0) {
                counter.add(player, kind.board(), amount);
            }
        }
    }
}
