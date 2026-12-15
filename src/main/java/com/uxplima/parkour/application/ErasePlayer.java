package com.uxplima.parkour.application;

import java.util.Objects;
import java.util.Optional;

import com.uxplima.parkour.application.port.ProfileRepository;
import com.uxplima.parkour.domain.ParkourProfile;
import com.uxplima.uxmlib.board.BoardStore;
import com.uxplima.uxmlib.board.Leaderboard;
import com.uxplima.uxmlib.board.Standings;

public final class ErasePlayer {

    private final ProfileRepository profiles;
    private final BoardStore boards;
    private final Standings standings;
    private final Leaderboard leaderboard;

    public ErasePlayer(ProfileRepository profiles, BoardStore boards, Standings standings, Leaderboard leaderboard) {
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.boards = Objects.requireNonNull(boards, "boards");
        this.standings = Objects.requireNonNull(standings, "standings");
        this.leaderboard = Objects.requireNonNull(leaderboard, "leaderboard");
    }

    public Optional<String> erase(String name) {
        Objects.requireNonNull(name, "name");
        Optional<ParkourProfile> found = profiles.named(name);
        found.ifPresent(profile -> {
            profiles.clearStats(profile.player());
            boards.erase(profile.player());
            if (standings.loaded(profile.player())) {
                standings.load(profile.player());
            }
            leaderboard.refresh();
        });
        return found.map(profile -> profile.name() == null ? name : profile.name());
    }
}
