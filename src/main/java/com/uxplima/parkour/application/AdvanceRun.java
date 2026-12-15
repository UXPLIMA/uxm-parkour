package com.uxplima.parkour.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.parkour.application.port.CourseBlocks;
import com.uxplima.parkour.application.port.Rewards;
import com.uxplima.parkour.application.port.RunEffects;
import com.uxplima.parkour.domain.BlockPosition;
import com.uxplima.parkour.domain.CourseBlock;
import com.uxplima.parkour.domain.Milestone;
import com.uxplima.parkour.domain.ParkourCourse;

public final class AdvanceRun {

    private final ParkourSessions sessions;
    private final CourseBlocks blocks;
    private final RunEffects effects;
    private final Rewards rewards;
    private final EndRun endRun;

    public AdvanceRun(
            ParkourSessions sessions, CourseBlocks blocks, RunEffects effects, Rewards rewards, EndRun endRun) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.blocks = Objects.requireNonNull(blocks, "blocks");
        this.effects = Objects.requireNonNull(effects, "effects");
        this.rewards = Objects.requireNonNull(rewards, "rewards");
        this.endRun = Objects.requireNonNull(endRun, "endRun");
    }

    public sealed interface Outcome {

        record Nothing() implements Outcome {}

        record Advanced(int jumps, Optional<Milestone> milestone, boolean rewardPaid) implements Outcome {}

        record Fell(int jumps, EndRun.Outcome ending) implements Outcome {}

        record Exhausted(int jumps, EndRun.Outcome ending) implements Outcome {}
    }

    public Outcome run(UUID player, BlockPosition standingOn, double feetY) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(standingOn, "standingOn");

        Optional<ParkourSession> found = sessions.find(player);
        if (found.isEmpty()) {
            return new Outcome.Nothing();
        }
        ParkourSession session = found.get();
        ParkourCourse course = session.course();

        if (session.rules().fall().hasFallen(course.currentBlock(), feetY)) {
            int jumps = course.jumps();
            return new Outcome.Fell(jumps, endRun.run(player, EndRun.Reason.FELL));
        }

        if (!(course.land(standingOn) instanceof ParkourCourse.Landing.Advanced advanced)) {
            return new Outcome.Nothing();
        }

        effects.jumped(player, session.world(), standingOn, advanced.jumps());
        extendAndRetire(session, course);

        if (course.isExhausted() && course.blocksAhead() == 0) {
            int jumps = course.jumps();
            return new Outcome.Exhausted(jumps, endRun.run(player, EndRun.Reason.EXHAUSTED));
        }

        Optional<Milestone> milestone = session.rules().milestones().reachedAt(advanced.jumps());
        boolean paid = false;
        if (milestone.isPresent()) {
            Milestone reached = milestone.get();
            paid = reached.paysMoney() && rewards.grant(player, reached.money());
        }
        return new Outcome.Advanced(advanced.jumps(), milestone, paid);
    }

    private void extendAndRetire(ParkourSession session, ParkourCourse course) {
        List<CourseBlock> placed = course.extend(session.rules().blocksAhead());
        if (!placed.isEmpty()) {
            blocks.placeAll(session.world(), placed);
            for (CourseBlock block : placed) {
                effects.blockPlaced(session.world(), block.position());
            }
        }

        List<CourseBlock> retired = course.retire(session.rules().blocksBehind());
        if (!retired.isEmpty()) {
            List<BlockPosition> positions =
                    retired.stream().map(CourseBlock::position).toList();
            blocks.removeAll(session.world(), positions);
            for (BlockPosition position : positions) {
                effects.blockRemoved(session.world(), position);
            }
        }
    }
}
