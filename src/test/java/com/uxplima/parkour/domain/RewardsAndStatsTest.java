package com.uxplima.parkour.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class RewardsAndStatsTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test
    void aMoneyGrantIsTheEconomyAndTheAmount() {
        assertThat(MoneyGrant.parse("  vault   25.5 ")).isEqualTo(new MoneyGrant("vault", new BigDecimal("25.5")));
        assertThatThrownBy(() -> MoneyGrant.parse("vault")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> MoneyGrant.parse("vault ten")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> MoneyGrant.parse("vault 0")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aMilestoneFiresOnItsExactJumpCount() {
        Milestone ten = new Milestone(10, List.of(MoneyGrant.parse("vault 5")), true);
        Milestones milestones = Milestones.of(List.of(ten, new Milestone(50, List.of(), false)));

        assertThat(milestones.reachedAt(10)).contains(ten);
        assertThat(milestones.reachedAt(11)).isEmpty();
        assertThat(ten.paysMoney()).isTrue();
        assertThat(milestones.reachedAt(50).orElseThrow().paysMoney()).isFalse();
    }

    @Test
    void twoMilestonesOnOneCountAreRefused() {
        assertThatThrownBy(() ->
                        Milestones.of(List.of(new Milestone(5, List.of(), false), new Milestone(5, List.of(), true))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aRunRaisesTheBestOnlyWhenItBeatsIt() {
        PlayerStats stats = PlayerStats.empty(PLAYER).afterRun(30).afterRun(12);

        assertThat(stats).isEqualTo(new PlayerStats(PLAYER, 30, 42L, 2));
    }

    @Test
    void clearingStatsKeepsTheChoices() {
        ParkourProfile profile = ParkourProfile.empty(PLAYER)
                .named("Steve")
                .withTheme("stone")
                .withDifficulty("hard")
                .afterRun(9);

        ParkourProfile cleared = profile.withoutStats();

        assertThat(cleared.stats()).isEqualTo(PlayerStats.empty(PLAYER));
        assertThat(cleared.theme()).isEqualTo("stone");
        assertThat(cleared.difficulty()).isEqualTo("hard");
        assertThat(cleared.name()).isEqualTo("Steve");
    }

    @Test
    void aPlayerHasFallenOnceTheyDropPastTheLimit() {
        FallRule rule = new FallRule(3);
        BlockPosition current = new BlockPosition(0, 64, 0);

        assertThat(rule.hasFallen(current, 61.0d)).isFalse();
        assertThat(rule.hasFallen(current, 60.9d)).isTrue();
    }

    @Test
    void anArenaStartNeedsRoomAboveIt() {
        Boundary low = Boundary.between(new BlockPosition(0, 64, 0), new BlockPosition(10, 65, 10));

        assertThatThrownBy(() -> new Arena(
                        "main", "world", new BlockPosition(0, 64, 0), Direction.NORTH, low, "normal", "stone"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
