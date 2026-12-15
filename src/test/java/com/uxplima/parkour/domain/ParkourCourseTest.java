package com.uxplima.parkour.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class ParkourCourseTest {

    private static final BlockPosition START = new BlockPosition(0, 64, 0);
    private static final Theme STONE = new Theme("stone", "STONE", List.of("STONE", "ANDESITE"));
    private static final Difficulty NORMAL = Difficulty.of("normal", 2, 4, 1, -1, 1);

    private static Arena arena(Boundary boundary) {
        return new Arena("main", "world", START, Direction.NORTH, boundary, "normal", "stone");
    }

    private static Arena wideArena() {
        return arena(Boundary.between(new BlockPosition(-60, 40, -60), new BlockPosition(60, 120, 60)));
    }

    @Test
    void everyNewBlockIsAReachableJumpFromTheOneBefore() {
        ParkourCourse course = ParkourCourse.begin(wideArena(), NORMAL, STONE, 42L);

        course.extend(40);

        List<CourseBlock> blocks = course.liveBlocks();
        assertThat(blocks).hasSize(41);
        for (int index = 1; index < blocks.size(); index++) {
            assertThat(JumpReach.isReachable(
                            blocks.get(index - 1).position(), blocks.get(index).position()))
                    .as("jump %d", index)
                    .isTrue();
        }
        assertThat(blocks).allSatisfy(block -> assertThat(STONE.materials()).contains(block.material()));
    }

    @Test
    void theSameSeedBuildsTheSameCourse() {
        ParkourCourse one = ParkourCourse.begin(wideArena(), NORMAL, STONE, 7L);
        ParkourCourse two = ParkourCourse.begin(wideArena(), NORMAL, STONE, 7L);

        assertThat(one.extend(20)).isEqualTo(two.extend(20));
    }

    @Test
    void theCourseStaysInsideItsBoundary() {
        Boundary boundary = Boundary.between(new BlockPosition(-8, 60, -8), new BlockPosition(8, 72, 8));
        ParkourCourse course = ParkourCourse.begin(arena(boundary), NORMAL, STONE, 3L);

        for (int round = 0; round < 30 && !course.isExhausted(); round++) {
            List<CourseBlock> ahead = course.liveBlocks();
            course.land(ahead.get(ahead.size() - 1).position());
            course.extend(3);
            course.retire(2);
        }

        assertThat(course.liveBlocks())
                .allSatisfy(block -> assertThat(boundary.containsWithHeadroom(block.position(), JumpReach.HEADROOM))
                        .isTrue());
    }

    @Test
    void landingAheadAdvancesAndLandingBehindChangesNothing() {
        ParkourCourse course = ParkourCourse.begin(wideArena(), NORMAL, STONE, 11L);
        List<CourseBlock> added = course.extend(3);

        assertThat(course.land(added.get(1).position())).isEqualTo(new ParkourCourse.Landing.Advanced(2));
        assertThat(course.jumps()).isEqualTo(2);
        assertThat(course.blocksAhead()).isEqualTo(1);
        assertThat(course.land(START)).isEqualTo(new ParkourCourse.Landing.Unchanged(2));
        assertThat(course.land(new BlockPosition(500, 64, 500))).isEqualTo(new ParkourCourse.Landing.OffCourse());
    }

    @Test
    void retiringKeepsOnlyTheBlocksBehindThatWereAskedFor() {
        ParkourCourse course = ParkourCourse.begin(wideArena(), NORMAL, STONE, 5L);
        List<CourseBlock> added = course.extend(5);
        course.land(added.get(3).position());

        List<CourseBlock> removed = course.retire(1);

        assertThat(removed).hasSize(3);
        assertThat(removed.get(0).position()).isEqualTo(START);
        assertThat(course.liveBlocks()).hasSize(3);
        assertThat(course.land(START)).isEqualTo(new ParkourCourse.Landing.OffCourse());
    }

    @Test
    void aBoundaryWithNoRoomExhaustsTheCourse() {
        Boundary tight = Boundary.between(START, START.plus(0, JumpReach.HEADROOM, 0));
        ParkourCourse course = ParkourCourse.begin(arena(tight), NORMAL, STONE, 1L);

        assertThat(course.extend(5)).isEmpty();
        assertThat(course.isExhausted()).isTrue();
    }
}
