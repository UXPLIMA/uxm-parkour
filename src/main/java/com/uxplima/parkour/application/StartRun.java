package com.uxplima.parkour.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.LongSupplier;

import com.uxplima.parkour.application.port.ArenaRepository;
import com.uxplima.parkour.application.port.CourseBlocks;
import com.uxplima.parkour.application.port.InventoryVault;
import com.uxplima.parkour.application.port.ParkourRules;
import com.uxplima.parkour.application.port.PlayerTransfer;
import com.uxplima.parkour.application.port.ProfileRepository;
import com.uxplima.parkour.application.port.RunEffects;
import com.uxplima.parkour.domain.Arena;
import com.uxplima.parkour.domain.CourseBlock;
import com.uxplima.parkour.domain.Difficulty;
import com.uxplima.parkour.domain.ParkourCourse;
import com.uxplima.parkour.domain.ParkourProfile;
import com.uxplima.parkour.domain.RunRules;
import com.uxplima.parkour.domain.Theme;

public final class StartRun {

    private final ArenaRepository arenas;
    private final ProfileRepository profiles;
    private final ParkourRules rules;
    private final ParkourSessions sessions;
    private final InventoryVault vault;
    private final PlayerTransfer transfer;
    private final CourseBlocks blocks;
    private final RunEffects effects;
    private final LongSupplier seeds;
    private final LongSupplier clock;

    public StartRun(
            ArenaRepository arenas,
            ProfileRepository profiles,
            ParkourRules rules,
            ParkourSessions sessions,
            InventoryVault vault,
            PlayerTransfer transfer,
            CourseBlocks blocks,
            RunEffects effects,
            LongSupplier seeds,
            LongSupplier clock) {
        this.arenas = Objects.requireNonNull(arenas, "arenas");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.rules = Objects.requireNonNull(rules, "rules");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.vault = Objects.requireNonNull(vault, "vault");
        this.transfer = Objects.requireNonNull(transfer, "transfer");
        this.blocks = Objects.requireNonNull(blocks, "blocks");
        this.effects = Objects.requireNonNull(effects, "effects");
        this.seeds = Objects.requireNonNull(seeds, "seeds");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public sealed interface Outcome {

        record Started(ParkourSession session) implements Outcome {}

        record AlreadyRunning(String arena) implements Outcome {}

        record NoSuchArena(String name) implements Outcome {}

        record NoArenas() implements Outcome {}
    }

    public Outcome run(UUID player, String arenaName) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(arenaName, "arenaName");
        Optional<Arena> arena = arenas.find(arenaName);
        if (arena.isEmpty()) {
            return new Outcome.NoSuchArena(arenaName);
        }
        return run(player, arena.get());
    }

    public Outcome run(UUID player) {
        Objects.requireNonNull(player, "player");
        List<Arena> all = arenas.all();
        if (all.isEmpty()) {
            return new Outcome.NoArenas();
        }
        return run(player, all.getFirst());
    }

    public Outcome run(UUID player, Arena arena) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(arena, "arena");

        Optional<ParkourSession> running = sessions.find(player);
        if (running.isPresent()) {
            return new Outcome.AlreadyRunning(running.get().arena().name());
        }

        ParkourProfile profile = profiles.find(player);
        Difficulty difficulty = resolveDifficulty(profile, arena);
        Theme theme = resolveTheme(profile, arena);
        RunRules runRules = rules.runRules();

        ParkourCourse course = ParkourCourse.begin(arena, difficulty, theme, seeds.getAsLong());
        ParkourSession session = new ParkourSession(player, arena, theme, course, runRules, clock.getAsLong());

        if (!sessions.open(session)) {
            return new Outcome.AlreadyRunning(arena.name());
        }
        transfer.rememberOrigin(player);
        if (!vault.holds(player)) {
            vault.store(player);
        }
        vault.equip(player, rules.sessionItems());

        course.extend(runRules.blocksAhead());
        blocks.placeAll(arena.world(), course.liveBlocks());
        for (CourseBlock block : course.liveBlocks()) {
            effects.blockPlaced(arena.world(), block.position());
        }
        transfer.standOn(player, arena.world(), arena.start());
        return new Outcome.Started(session);
    }

    private Difficulty resolveDifficulty(ParkourProfile profile, Arena arena) {
        String chosen = profile.difficulty();
        if (chosen != null) {
            Optional<Difficulty> byPlayer = rules.difficulty(chosen);
            if (byPlayer.isPresent()) {
                return byPlayer.get();
            }
        }
        return rules.difficulty(arena.difficulty()).orElseGet(rules::defaultDifficulty);
    }

    private Theme resolveTheme(ParkourProfile profile, Arena arena) {
        String chosen = profile.theme();
        if (chosen != null) {
            Optional<Theme> byPlayer = rules.theme(chosen);
            if (byPlayer.isPresent()) {
                return byPlayer.get();
            }
        }
        return rules.theme(arena.theme()).orElseGet(rules::defaultTheme);
    }
}
