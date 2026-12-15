package com.uxplima.parkour.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.uxplima.parkour.domain.BoardKind;
import com.uxplima.uxmlib.board.Board;
import org.junit.jupiter.api.Test;

class RunBoardsTest {

    private static final UUID ALEX = UUID.randomUUID();

    @Test
    void aRunAddsItsJumpsToBestAndJumpsAndOneToRuns() {
        List<String> added = new ArrayList<>();
        RunBoards boards = new RunBoards((player, board, amount) -> added.add(board.word() + "=" + amount));

        boards.runEnded(ALEX, 12);

        assertThat(added).containsExactly("best=12", "jumps=12", "runs=1");
    }

    @Test
    void aRunOfNoJumpsAddsToNoBoard() {
        List<String> added = new ArrayList<>();
        new RunBoards((player, board, amount) -> added.add(board.word())).runEnded(ALEX, 0);

        assertThat(added).isEmpty();
    }

    @Test
    void theLongestRunIsARecordAndTheRestCount() {
        assertThat(BoardKind.BEST.board().kind()).isEqualTo(Board.Kind.RECORD);
        assertThat(BoardKind.JUMPS.board().kind()).isEqualTo(Board.Kind.COUNTER);
        assertThat(BoardKind.byWord("runs")).contains(BoardKind.RUNS);
    }
}
