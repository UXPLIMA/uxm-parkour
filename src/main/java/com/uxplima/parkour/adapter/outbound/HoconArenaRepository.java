package com.uxplima.parkour.adapter.outbound;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.parkour.application.port.ArenaRepository;
import com.uxplima.parkour.domain.Arena;
import com.uxplima.parkour.domain.ArenaDefinition;
import com.uxplima.parkour.domain.BlockPosition;
import com.uxplima.parkour.domain.Direction;
import com.uxplima.uxmlib.config.HoconConfig;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

public final class HoconArenaRepository implements ArenaRepository {

    private static final String SECTION = "arenas";

    private final Path file;
    private final Logger logger;
    private volatile Map<String, ArenaDefinition> definitions;

    public HoconArenaRepository(Path file, Logger logger) {
        this.file = Objects.requireNonNull(file, "file");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.definitions = readAll();
    }

    @Override
    public Optional<Arena> find(String name) {
        Objects.requireNonNull(name, "name");
        return definition(name).filter(ArenaDefinition::enabled).flatMap(ArenaDefinition::arena);
    }

    @Override
    public List<Arena> all() {
        return definitions.values().stream()
                .filter(ArenaDefinition::enabled)
                .map(ArenaDefinition::arena)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public Optional<ArenaDefinition> definition(String id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(definitions.get(id.toLowerCase(Locale.ROOT)));
    }

    @Override
    public List<ArenaDefinition> definitions() {
        return List.copyOf(definitions.values());
    }

    @Override
    public synchronized void save(ArenaDefinition definition) {
        Objects.requireNonNull(definition, "definition");
        HoconConfig config = HoconConfig.load(file);
        try {
            write(config.root().node(SECTION, definition.id().toLowerCase(Locale.ROOT)), definition);
        } catch (SerializationException cannotWrite) {
            throw new IllegalStateException("Cannot write the arena " + definition.id(), cannotWrite);
        }
        config.save();
        this.definitions = readAll();
    }

    @Override
    public synchronized boolean delete(String id) {
        Objects.requireNonNull(id, "id");
        String key = id.toLowerCase(Locale.ROOT);
        if (!definitions.containsKey(key)) {
            return false;
        }
        HoconConfig config = HoconConfig.load(file);
        config.root().node(SECTION).removeChild(key);
        config.save();
        this.definitions = readAll();
        return true;
    }

    private Map<String, ArenaDefinition> readAll() {
        HoconConfig config = HoconConfig.load(file);
        Map<String, ArenaDefinition> found = new LinkedHashMap<>();
        for (String key : config.keys(SECTION)) {
            String id = key.toLowerCase(Locale.ROOT);
            try {
                found.put(id, read(config, key));
            } catch (RuntimeException unreadable) {
                logger.warn("Skipping the arena {}: {}", key, unreadable.getMessage());
            }
        }
        return found;
    }

    private static ArenaDefinition read(HoconConfig config, String key) {
        String base = SECTION + "." + key + ".";
        ConfigurationNode arena = config.root().node(SECTION, key);
        return new ArenaDefinition(
                key.toLowerCase(Locale.ROOT),
                config.getString(base + "world", "world"),
                readPosition(arena.node("start")),
                readHeading(config.getString(base + "heading", "")),
                readPosition(arena.node("corner-one")),
                readPosition(arena.node("corner-two")),
                config.getString(base + "difficulty", "normal"),
                config.getString(base + "theme", "stone"),
                readEnabled(arena.node("enabled")));
    }

    private static boolean readEnabled(ConfigurationNode node) {
        return node.virtual() || node.getBoolean(true);
    }

    private static @Nullable Direction readHeading(String written) {
        return written.isBlank() ? null : Direction.valueOf(written.toUpperCase(Locale.ROOT));
    }

    private static @Nullable BlockPosition readPosition(ConfigurationNode node) {
        if (node.virtual() || node.empty()) {
            return null;
        }
        return new BlockPosition(
                node.node("x").getInt(0),
                node.node("y").getInt(0),
                node.node("z").getInt(0));
    }

    private static void write(ConfigurationNode node, ArenaDefinition definition) throws SerializationException {
        node.node("world").set(definition.world());
        node.node("difficulty").set(definition.difficulty());
        node.node("theme").set(definition.theme());
        node.node("enabled").set(definition.enabled());
        writeHeading(node.node("heading"), definition.heading());
        writePosition(node.node("start"), definition.start());
        writePosition(node.node("corner-one"), definition.cornerOne());
        writePosition(node.node("corner-two"), definition.cornerTwo());
    }

    private static void writeHeading(ConfigurationNode node, @Nullable Direction heading)
            throws SerializationException {
        if (heading == null) {
            node.set(null);
            return;
        }
        node.set(heading.name());
    }

    private static void writePosition(ConfigurationNode node, @Nullable BlockPosition position)
            throws SerializationException {
        if (position == null) {
            node.set(null);
            return;
        }
        node.node("x").set(position.x());
        node.node("y").set(position.y());
        node.node("z").set(position.z());
    }

    public List<String> names() {
        return new ArrayList<>(definitions.keySet());
    }
}
