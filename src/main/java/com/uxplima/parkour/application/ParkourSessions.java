package com.uxplima.parkour.application;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ParkourSessions {

    private final Map<UUID, ParkourSession> byPlayer = new ConcurrentHashMap<>();

    public Optional<ParkourSession> find(UUID player) {
        Objects.requireNonNull(player, "player");
        return Optional.ofNullable(byPlayer.get(player));
    }

    public boolean contains(UUID player) {
        Objects.requireNonNull(player, "player");
        return byPlayer.containsKey(player);
    }

    public boolean open(ParkourSession session) {
        Objects.requireNonNull(session, "session");
        return byPlayer.putIfAbsent(session.player(), session) == null;
    }

    public Optional<ParkourSession> close(UUID player) {
        Objects.requireNonNull(player, "player");
        return Optional.ofNullable(byPlayer.remove(player));
    }

    public List<ParkourSession> all() {
        return List.copyOf(byPlayer.values());
    }

    public int size() {
        return byPlayer.size();
    }
}
