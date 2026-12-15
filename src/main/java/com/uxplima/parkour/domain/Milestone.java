package com.uxplima.parkour.domain;

import java.util.List;
import java.util.Objects;

public record Milestone(int jumps, List<MoneyGrant> money, boolean broadcast) {

    public Milestone {
        Objects.requireNonNull(money, "money");
        if (jumps < 1) {
            throw new IllegalArgumentException("a milestone must be at least 1 jump, got: " + jumps);
        }
        money = List.copyOf(money);
    }

    public boolean paysMoney() {
        return !money.isEmpty();
    }
}
