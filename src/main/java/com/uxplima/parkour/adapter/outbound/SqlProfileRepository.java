package com.uxplima.parkour.adapter.outbound;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.parkour.application.port.ProfileRepository;
import com.uxplima.parkour.domain.ParkourProfile;
import com.uxplima.parkour.domain.PlayerStats;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StatementBinder;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class SqlProfileRepository implements ProfileRepository, Listener {

    private static final List<String> COLUMNS =
            List.of("player_id", "best_run", "total_jumps", "total_runs", "theme", "difficulty", "player_name");
    private final String table;
    private final String selectOneSql;
    private final String selectNamedSql;
    private final String clearStatsSql;

    private final Database database;
    private final Scheduler scheduler;
    private final Logger logger;
    private final Map<UUID, ParkourProfile> loaded = new ConcurrentHashMap<>();
    private final DataSynchronizer sync;

    static final String CHANNEL = "uxmparkour:profile";

    public SqlProfileRepository(
            Database database, String table, Scheduler scheduler, Logger logger, DataSynchronizer sync) {
        this.table = Objects.requireNonNull(table, "table");
        this.selectOneSql = "SELECT best_run, total_jumps, total_runs, theme, difficulty, player_name" + " FROM "
                + table + " WHERE player_id = ?";
        this.selectNamedSql = "SELECT player_id, best_run, total_jumps, total_runs, theme, difficulty, player_name"
                + " FROM " + table + " WHERE LOWER(player_name) = LOWER(?)";
        this.clearStatsSql =
                "UPDATE " + table + " SET best_run = 0, total_jumps = 0, total_runs = 0 WHERE player_id = ?";
        this.database = Objects.requireNonNull(database, "database");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.sync = Objects.requireNonNull(sync, "sync");
        sync.subscribe(CHANNEL, this::heard);
    }

    @Override
    public ParkourProfile find(UUID player) {
        Objects.requireNonNull(player, "player");
        ParkourProfile held = loaded.get(player);
        return held != null ? held : ParkourProfile.empty(player);
    }

    @Override
    public void save(ParkourProfile profile) {
        Objects.requireNonNull(profile, "profile");
        loaded.put(profile.player(), profile);
        scheduler.async(() -> write(profile));
    }

    @Override
    public Optional<ParkourProfile> named(String name) {
        Objects.requireNonNull(name, "name");
        @Nullable ParkourProfile row = database.transaction(sql -> sql.queryFirst(
                        selectNamedSql,
                        statement -> statement.setString(1, name),
                        result -> toProfile(UUID.fromString(result.getString("player_id")), result))
                .orElse(null));
        return Optional.ofNullable(row);
    }

    @Override
    public void clearStats(UUID player) {
        Objects.requireNonNull(player, "player");
        database.inTransaction(
                sql -> sql.update(clearStatsSql, statement -> statement.setString(1, player.toString())));
        loaded.computeIfPresent(player, (id, held) -> held.withoutStats());
        tell(player);
    }

    public void loadOnline(Map<UUID, String> players) {
        Map<UUID, String> here = Map.copyOf(Objects.requireNonNull(players, "players"));
        if (here.isEmpty()) {
            return;
        }
        scheduler.async(() -> here.forEach(
                (player, name) -> loaded.putIfAbsent(player, read(player).named(name))));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        UUID player = event.getUniqueId();
        loaded.putIfAbsent(player, read(player).named(event.getName()));
    }

    private ParkourProfile read(UUID player) {
        try {
            return row(player).orElseGet(() -> ParkourProfile.empty(player));
        } catch (RuntimeException unreadable) {
            logger.error("Cannot read the parkour profile of {}", player, unreadable);
            return ParkourProfile.empty(player);
        }
    }

    private Optional<ParkourProfile> row(UUID player) {
        @Nullable ParkourProfile row = database.transaction(sql -> sql.queryFirst(
                        selectOneSql,
                        statement -> statement.setString(1, player.toString()),
                        result -> toProfile(player, result))
                .orElse(null));
        return Optional.ofNullable(row);
    }

    private void tell(UUID player) {
        try {
            sync.publish(CHANNEL, player.toString());
        } catch (RuntimeException notTold) {
            logger.warn("Cannot tell the network that the parkour profile of {} changed", player, notTold);
        }
    }

    private void heard(String message) {
        UUID player = UUID.fromString(message);
        if (!loaded.containsKey(player)) {
            return;
        }
        row(player)
                .ifPresent(fresh -> loaded.computeIfPresent(player, (id, held) -> {
                    String name = held.name();
                    return fresh.name() == null && name != null ? fresh.named(name) : fresh;
                }));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        loaded.remove(event.getPlayer().getUniqueId());
    }

    private void write(ParkourProfile profile) {
        String upsert = database.dialect().upsert(table, "player_id", COLUMNS);
        StatementBinder binder = statement -> {
            statement.setString(1, profile.player().toString());
            statement.setInt(2, profile.stats().bestRun());
            statement.setLong(3, profile.stats().totalJumps());
            statement.setInt(4, profile.stats().totalRuns());
            statement.setString(5, profile.theme() == null ? "" : profile.theme());
            statement.setString(6, profile.difficulty() == null ? "" : profile.difficulty());
            statement.setString(7, profile.name());
        };
        try {
            database.inTransaction(sql -> sql.update(upsert, binder));
        } catch (RuntimeException unwritable) {
            logger.error("Cannot write the parkour profile of {}", profile.player(), unwritable);
            return;
        }
        tell(profile.player());
    }

    private static ParkourProfile toProfile(UUID player, ResultSet row) throws SQLException {
        PlayerStats stats =
                new PlayerStats(player, row.getInt("best_run"), row.getLong("total_jumps"), row.getInt("total_runs"));
        return new ParkourProfile(
                stats,
                blankToNull(row.getString("player_name")),
                blankToNull(row.getString("theme")),
                blankToNull(row.getString("difficulty")));
    }

    private static @Nullable String blankToNull(@Nullable String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
