package com.uxplima.parkour.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.parkour.application.port.CourseBlocks;
import com.uxplima.parkour.application.port.InventoryVault;
import com.uxplima.parkour.application.port.PlayerTransfer;
import com.uxplima.parkour.application.port.ProfileRepository;
import com.uxplima.parkour.application.port.RunEffects;
import com.uxplima.parkour.domain.BlockPosition;
import com.uxplima.parkour.domain.CourseBlock;
import com.uxplima.parkour.domain.ParkourProfile;

public final class EndRun {

    public enum Reason {
        LEFT,
        FELL,
        QUIT,
        RESTARTED,
        SHUTDOWN,
        EXHAUSTED
    }

    private final ParkourSessions sessions;
    private final ProfileRepository profiles;
    private final InventoryVault vault;
    private final PlayerTransfer transfer;
    private final CourseBlocks blocks;
    private final RunEffects effects;
    private final RunBoards boards;

    public EndRun(
            ParkourSessions sessions,
            ProfileRepository profiles,
            InventoryVault vault,
            PlayerTransfer transfer,
            CourseBlocks blocks,
            RunEffects effects,
            RunBoards boards) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.vault = Objects.requireNonNull(vault, "vault");
        this.transfer = Objects.requireNonNull(transfer, "transfer");
        this.blocks = Objects.requireNonNull(blocks, "blocks");
        this.effects = Objects.requireNonNull(effects, "effects");
        this.boards = Objects.requireNonNull(boards, "boards");
    }

    public sealed interface Outcome {

        record Ended(Reason reason, int jumps, int bestRun, boolean isPersonalBest) implements Outcome {}

        record NotRunning() implements Outcome {}
    }

    public Outcome run(UUID player, Reason reason) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(reason, "reason");

        Optional<ParkourSession> closed = sessions.close(player);
        if (closed.isEmpty()) {
            return vault.restore(player) ? new Outcome.Ended(reason, 0, 0, false) : new Outcome.NotRunning();
        }
        ParkourSession session = closed.get();
        int jumps = session.jumps();

        clearCourse(session);
        if (reason != Reason.RESTARTED) {
            vault.restore(player);
            transfer.returnToOrigin(player);
        }

        ParkourProfile before = profiles.find(player);
        int previousBest = before.stats().bestRun();
        profiles.save(before.afterRun(jumps));
        boards.runEnded(player, jumps);
        return new Outcome.Ended(reason, jumps, Math.max(previousBest, jumps), jumps > previousBest);
    }

    public int endEverything(Reason reason) {
        Objects.requireNonNull(reason, "reason");
        List<ParkourSession> running = sessions.all();
        for (ParkourSession session : running) {
            run(session.player(), reason);
        }
        for (UUID holder : vault.holders()) {
            vault.restore(holder);
        }
        return running.size();
    }

    private void clearCourse(ParkourSession session) {
        List<CourseBlock> live = session.course().liveBlocks();
        List<BlockPosition> positions = live.stream().map(CourseBlock::position).toList();
        blocks.removeAll(session.world(), positions);
        for (BlockPosition position : positions) {
            effects.blockRemoved(session.world(), position);
        }
    }
}
