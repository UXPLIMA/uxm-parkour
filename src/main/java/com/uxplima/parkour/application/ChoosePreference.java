package com.uxplima.parkour.application;

import java.util.Objects;
import java.util.UUID;

import com.uxplima.parkour.application.port.ParkourRules;
import com.uxplima.parkour.application.port.ProfileRepository;
import com.uxplima.parkour.domain.ParkourProfile;

public final class ChoosePreference {

    private final ProfileRepository profiles;
    private final ParkourRules rules;

    public ChoosePreference(ProfileRepository profiles, ParkourRules rules) {
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.rules = Objects.requireNonNull(rules, "rules");
    }

    public sealed interface Outcome {

        record Chosen(String id) implements Outcome {}

        record Cleared() implements Outcome {}

        record NoSuchOption(String id) implements Outcome {}
    }

    public Outcome theme(UUID player, String id) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(id, "id");
        if (rules.theme(id).isEmpty()) {
            return new Outcome.NoSuchOption(id);
        }
        ParkourProfile profile = profiles.find(player);
        profiles.save(profile.withTheme(id));
        return new Outcome.Chosen(id);
    }

    public Outcome difficulty(UUID player, String id) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(id, "id");
        if (rules.difficulty(id).isEmpty()) {
            return new Outcome.NoSuchOption(id);
        }
        ParkourProfile profile = profiles.find(player);
        profiles.save(profile.withDifficulty(id));
        return new Outcome.Chosen(id);
    }

    public Outcome clear(UUID player) {
        Objects.requireNonNull(player, "player");
        ParkourProfile profile = profiles.find(player);
        profiles.save(profile.withTheme(null).withDifficulty(null));
        return new Outcome.Cleared();
    }
}
