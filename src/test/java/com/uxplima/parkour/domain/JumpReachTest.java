package com.uxplima.parkour.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

class JumpReachTest {

    private static final BlockPosition ORIGIN = new BlockPosition(0, 64, 0);

    @Test
    void aFlatJumpReachesFourBlocksAndNoFurther() {
        assertThat(JumpReach.isReachable(ORIGIN, ORIGIN.plus(4, 0, 0))).isTrue();
        assertThat(JumpReach.isReachable(ORIGIN, ORIGIN.plus(5, 0, 0))).isFalse();
    }

    @Test
    void aRiseShortensTheJumpAndADropLengthensIt() {
        assertThat(JumpReach.isReachable(ORIGIN, ORIGIN.plus(3, 1, 0))).isTrue();
        assertThat(JumpReach.isReachable(ORIGIN, ORIGIN.plus(4, 1, 0))).isFalse();
        assertThat(JumpReach.isReachable(ORIGIN, ORIGIN.plus(5, -1, 0))).isTrue();
        assertThat(JumpReach.isReachable(ORIGIN, ORIGIN.plus(6, -3, 0))).isTrue();
    }

    @Test
    void twoBlocksUpIsNeverReachable() {
        assertThat(JumpReach.isReachable(ORIGIN, ORIGIN.plus(2, 2, 0))).isFalse();
        assertThat(JumpReach.maximumDistanceSquared(2)).isNegative();
    }

    @Test
    void aBlockRightBesideIsNotAJump() {
        assertThat(JumpReach.isReachable(ORIGIN, ORIGIN.plus(1, 0, 0))).isFalse();
        assertThat(JumpReach.isReachable(ORIGIN, ORIGIN.plus(1, 0, 1))).isFalse();
        assertThat(JumpReach.isReachable(ORIGIN, ORIGIN.plus(2, 0, 0))).isTrue();
    }

    @Test
    void aDifficultyKeepsOnlyReachableJumps() {
        Difficulty easy = Difficulty.of("easy", 1, 6, 1, 0, 1);

        assertThat(easy.jumps())
                .isNotEmpty()
                .allSatisfy(jump -> assertThat(JumpReach.isReachable(jump)).isTrue());
        assertThat(easy.jumps()).doesNotContain(new JumpOffset(5, 0, 0), new JumpOffset(1, 0, 0));
    }

    @Test
    void aDifficultyWithNoReachableJumpIsRefused() {
        assertThatThrownBy(() -> Difficulty.of("hopeless", 7, 9, 0, 0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("hopeless");
        assertThatThrownBy(() -> Difficulty.of("upside", 2, 1, 0, 0, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aDirectionTurnsTheOffsetIntoTheWorld() {
        JumpOffset jump = new JumpOffset(3, 1, 0);

        assertThat(Direction.NORTH.apply(ORIGIN, jump)).isEqualTo(new BlockPosition(1, 64, -3));
        assertThat(Direction.EAST.apply(ORIGIN, jump)).isEqualTo(new BlockPosition(3, 64, 1));
        assertThat(List.of(Direction.NORTH.right(), Direction.NORTH.left(), Direction.NORTH.back()))
                .containsExactly(Direction.EAST, Direction.WEST, Direction.SOUTH);
    }
}
