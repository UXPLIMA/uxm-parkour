package com.uxplima.parkour.adapter.outbound;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.OfflinePlayer;

import com.uxplima.parkour.application.ParkourSession;
import com.uxplima.parkour.application.ParkourSessions;
import com.uxplima.parkour.application.port.ProfileRepository;
import com.uxplima.parkour.domain.ParkourProfile;
import com.uxplima.uxmlib.board.BoardAnswers;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderExpansions;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderProvider;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderRegistry;
import org.jspecify.annotations.Nullable;

public final class ParkourPlaceholders {

    public static final String IDENTIFIER = "uxmparkour";

    private static final String AUTHOR = "UXPLIMA";

    private static final String TOP = "top";

    private static final String RANK = "rank";

    private static final String VALUE = "value";

    private static final String RESETS = "resets";

    private static final String HEAD = "head";

    private final ParkourSessions sessions;
    private final ProfileRepository profiles;
    private final BoardAnswers boards;

    public ParkourPlaceholders(ParkourSessions sessions, ProfileRepository profiles, BoardAnswers boards) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.boards = Objects.requireNonNull(boards, "boards");
    }

    public Optional<Runnable> register(String version) {
        Objects.requireNonNull(version, "version");
        return PlaceholderExpansions.registered(IDENTIFIER, registry(), AUTHOR, version);
    }

    PlaceholderRegistry registry() {
        PlaceholderRegistry registry = new PlaceholderRegistry();
        for (Placeholder placeholder : Placeholder.values()) {
            registry.register(placeholder.suffix, placeholder.provider(this));
        }
        for (String family : List.of(TOP, RANK, VALUE, RESETS, HEAD)) {
            registry.register(family, (reader, params) -> boardAnswer(reader, family, params));
        }
        return registry;
    }

    private enum Placeholder {
        CURRENT("current"),
        ARENA("arena"),
        BEST("best"),
        TOTAL_JUMPS("total_jumps"),
        TOTAL_RUNS("total_runs"),
        THEME("theme"),
        DIFFICULTY("difficulty");

        private final String suffix;

        Placeholder(String suffix) {
            this.suffix = suffix;
        }

        private PlaceholderProvider provider(ParkourPlaceholders owner) {
            return (player, params) -> owner.answer(this, player);
        }
    }

    private @Nullable String answer(Placeholder placeholder, @Nullable OfflinePlayer player) {
        if (player == null) {
            return null;
        }
        UUID id = player.getUniqueId();
        Optional<ParkourSession> session = sessions.find(id);
        ParkourProfile profile = profiles.find(id);

        return switch (placeholder) {
            case CURRENT -> String.valueOf(session.map(ParkourSession::jumps).orElse(0));
            case ARENA -> session.map(run -> run.arena().name()).orElse("");
            case BEST -> String.valueOf(profile.stats().bestRun());
            case TOTAL_JUMPS -> String.valueOf(profile.stats().totalJumps());
            case TOTAL_RUNS -> String.valueOf(profile.stats().totalRuns());
            case THEME -> orEmpty(profile.theme());
            case DIFFICULTY -> orEmpty(profile.difficulty());
        };
    }

    private @Nullable String boardAnswer(@Nullable OfflinePlayer reader, String family, String params) {
        String request = params.isEmpty() ? family : family + "_" + params;
        return reader == null
                ? boards.answer(null, null, request)
                : boards.answer(reader.getUniqueId(), reader.getName(), request);
    }

    private static String orEmpty(@Nullable String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
