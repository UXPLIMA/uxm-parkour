package com.uxplima.parkour.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.parkour.domain.Arena;

public final class RestartRun {

    private final ParkourSessions sessions;
    private final EndRun endRun;
    private final StartRun startRun;

    public RestartRun(ParkourSessions sessions, EndRun endRun, StartRun startRun) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.endRun = Objects.requireNonNull(endRun, "endRun");
        this.startRun = Objects.requireNonNull(startRun, "startRun");
    }

    public sealed interface Outcome {

        record Restarted(int previousJumps, ParkourSession session) implements Outcome {}

        record NotRunning() implements Outcome {}

        record CouldNotStart(int previousJumps, StartRun.Outcome reason) implements Outcome {}
    }

    public Outcome run(UUID player) {
        Objects.requireNonNull(player, "player");

        Optional<ParkourSession> running = sessions.find(player);
        if (running.isEmpty()) {
            return new Outcome.NotRunning();
        }
        Arena arena = running.get().arena();

        EndRun.Outcome ended = endRun.run(player, EndRun.Reason.RESTARTED);
        int previousJumps = ended instanceof EndRun.Outcome.Ended done ? done.jumps() : 0;

        StartRun.Outcome started = startRun.run(player, arena);
        if (started instanceof StartRun.Outcome.Started fresh) {
            return new Outcome.Restarted(previousJumps, fresh.session());
        }
        return new Outcome.CouldNotStart(previousJumps, started);
    }
}
