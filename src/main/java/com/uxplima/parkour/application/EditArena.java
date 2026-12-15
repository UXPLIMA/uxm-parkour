package com.uxplima.parkour.application;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

import com.uxplima.parkour.application.port.ArenaRepository;
import com.uxplima.parkour.application.port.ParkourRules;
import com.uxplima.parkour.domain.ArenaDefinition;
import com.uxplima.parkour.domain.ArenaDefinition.Piece;
import com.uxplima.parkour.domain.BlockPosition;
import com.uxplima.parkour.domain.Direction;

public final class EditArena {

    private static final Pattern ID = Pattern.compile("[a-z0-9][a-z0-9_-]{0,31}");

    private final ArenaRepository arenas;
    private final ParkourRules rules;

    public EditArena(ArenaRepository arenas, ParkourRules rules) {
        this.arenas = Objects.requireNonNull(arenas, "arenas");
        this.rules = Objects.requireNonNull(rules, "rules");
    }

    public sealed interface Outcome {

        record Created(ArenaDefinition definition) implements Outcome {}

        record Updated(ArenaDefinition definition) implements Outcome {}

        record Unknown(String id) implements Outcome {}

        record Exists(String id) implements Outcome {}

        record Rejected(String value) implements Outcome {}

        record NotReady(List<Piece> missing) implements Outcome {}

        record Illegal(ArenaDefinition.Fault fault) implements Outcome {}

        record Shut(ArenaDefinition definition) implements Outcome {}
    }

    public Outcome create(String id, String world) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(world, "world");
        String key = id.toLowerCase(Locale.ROOT);
        if (!ID.matcher(key).matches()) {
            return new Outcome.Rejected(id);
        }
        if (arenas.definition(key).isPresent()) {
            return new Outcome.Exists(key);
        }
        ArenaDefinition created = ArenaDefinition.empty(
                key, world, rules.defaultDifficulty().id(), rules.defaultTheme().id());
        arenas.save(created);
        return new Outcome.Created(created);
    }

    public Outcome setPosition(String id, Piece piece, String world, BlockPosition at) {
        Objects.requireNonNull(piece, "piece");
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(at, "at");
        if (piece == Piece.HEADING) {
            return new Outcome.Rejected(piece.id());
        }
        return change(id, definition -> definition.inWorld(world).with(piece, at));
    }

    public Outcome setHeading(String id, Direction heading) {
        Objects.requireNonNull(heading, "heading");
        return change(id, definition -> definition.withHeading(heading));
    }

    public Outcome setDifficulty(String id, String difficulty) {
        Objects.requireNonNull(difficulty, "difficulty");
        String wanted = difficulty.toLowerCase(Locale.ROOT);
        if (rules.difficulty(wanted).isEmpty()) {
            return new Outcome.Rejected(difficulty);
        }
        return change(id, definition -> definition.withDifficulty(wanted));
    }

    public Outcome setTheme(String id, String theme) {
        Objects.requireNonNull(theme, "theme");
        String wanted = theme.toLowerCase(Locale.ROOT);
        if (rules.theme(wanted).isEmpty()) {
            return new Outcome.Rejected(theme);
        }
        return change(id, definition -> definition.withTheme(wanted));
    }

    public Outcome setWorld(String id, String world) {
        Objects.requireNonNull(world, "world");
        return change(id, definition -> definition.inWorld(world));
    }

    public Outcome enable(String id) {
        Optional<ArenaDefinition> found = find(id);
        if (found.isEmpty()) {
            return new Outcome.Unknown(key(id));
        }
        ArenaDefinition definition = found.get();
        List<Piece> missing = definition.missing();
        if (!missing.isEmpty()) {
            return new Outcome.NotReady(missing);
        }
        Optional<ArenaDefinition.Fault> fault = definition.fault();
        if (fault.isPresent()) {
            return new Outcome.Illegal(fault.get());
        }
        return write(definition.enabled(true));
    }

    public Outcome disable(String id) {
        return change(id, definition -> definition.enabled(false));
    }

    public Optional<ArenaDefinition> find(String id) {
        Objects.requireNonNull(id, "id");
        return arenas.definition(key(id));
    }

    private Outcome change(String id, UnaryOperator<ArenaDefinition> edit) {
        Objects.requireNonNull(id, "id");
        Optional<ArenaDefinition> found = find(id);
        if (found.isEmpty()) {
            return new Outcome.Unknown(key(id));
        }
        return write(edit.apply(found.get()));
    }

    private Outcome write(ArenaDefinition definition) {
        if (definition.enabled() && definition.arena().isEmpty()) {
            ArenaDefinition shut = definition.enabled(false);
            arenas.save(shut);
            return new Outcome.Shut(shut);
        }
        arenas.save(definition);
        return new Outcome.Updated(definition);
    }

    private static String key(String id) {
        return id.toLowerCase(Locale.ROOT);
    }
}
