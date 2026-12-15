package com.uxplima.parkour.adapter.inbound.command;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.StringTokenizer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.uxplima.parkour.adapter.inbound.gui.ArenaMenus;
import com.uxplima.parkour.adapter.outbound.PluginSettings;
import com.uxplima.parkour.application.EditArena;
import com.uxplima.parkour.application.EndRun;
import com.uxplima.parkour.application.ErasePlayer;
import com.uxplima.parkour.application.message.Keys;
import com.uxplima.parkour.application.port.ArenaRepository;
import com.uxplima.parkour.domain.ArenaDefinition;
import com.uxplima.parkour.domain.ArenaDefinition.Piece;
import com.uxplima.parkour.domain.BlockPosition;
import com.uxplima.parkour.domain.Direction;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthReport;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

@FromConfig(value = AdminCommand.KEY, fallbackName = "uxmparkour", description = "Administer the parkour")
public final class AdminCommand {

    public static final String KEY = "uxmparkour";

    private static final String HERE = "here";

    private final PluginSettings settings;
    private final EditArena editArena;
    private final ArenaRepository arenas;
    private final EndRun endRun;
    private final ArenaMenus menus;
    private final Messages messages;
    private final String version;

    private final Scheduler scheduler;
    private final Supplier<List<HealthCheck>> health;
    private final ErasePlayer erase;

    public AdminCommand(
            PluginSettings settings,
            EditArena editArena,
            ArenaRepository arenas,
            EndRun endRun,
            ArenaMenus menus,
            Messages messages,
            String version,
            Scheduler scheduler,
            Supplier<List<HealthCheck>> health,
            ErasePlayer erase) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.editArena = Objects.requireNonNull(editArena, "editArena");
        this.arenas = Objects.requireNonNull(arenas, "arenas");
        this.endRun = Objects.requireNonNull(endRun, "endRun");
        this.menus = Objects.requireNonNull(menus, "menus");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.version = Objects.requireNonNull(version, "version");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.health = Objects.requireNonNull(health, "health");
        this.erase = Objects.requireNonNull(erase, "erase");
    }

    @FromConfig(value = "reset", fallbackName = "reset", description = "Take a runner off the record and every board")
    @Permission("uxmparkour.admin.reset")
    public void reset(Sender sender, @Arg("player") @SuggestUsing(PlayerNames.KEY) String name) {
        scheduler.async(() -> erase.erase(name)
                .ifPresentOrElse(
                        erased -> messages.send(sender.bukkit(), Keys.STATS_RESET, Text.placeholder("player", erased)),
                        () -> messages.send(sender.bukkit(), Keys.STATS_UNKNOWN, Text.placeholder("player", name))));
    }

    @FromConfig(value = "reload", fallbackName = "reload", description = "Read the configuration and the content again")
    @Permission("uxmparkour.admin.reload")
    public void reload(Sender sender) {
        long startedAt = System.nanoTime();
        try {
            settings.reload();
        } catch (RuntimeException reloadFailed) {
            messages.send(sender.bukkit(), Keys.RELOAD_FAILED);
            throw reloadFailed;
        }
        long millis = (System.nanoTime() - startedAt) / 1_000_000L;
        messages.send(sender.bukkit(), Keys.RELOADED, Text.placeholder("ms", String.valueOf(millis)));
    }

    @FromConfig(value = "version", fallbackName = "version", description = "Read the version this server runs")
    @Permission("uxmparkour.admin.version")
    public void version(Sender sender) {
        messages.send(sender.bukkit(), Keys.VERSION, Text.placeholder("version", version));
    }

    @FromConfig(
            value = "create",
            fallbackName = "create",
            description = "Write a new arena, empty and shut, then open its editor")
    @Permission("uxmparkour.admin.create")
    public void create(
            Sender sender,
            @Arg("name") String name,
            @Arg(value = "world", optional = true) @SuggestUsing(SuggestionKeys.WORLD) String world) {
        @Nullable Player player = sender.player().orElse(null);
        String inWorld =
                world.isBlank() ? (player == null ? "" : player.getWorld().getName()) : world;
        if (inWorld.isBlank()) {
            messages.send(sender.bukkit(), Keys.ARENA_WORLD_NEEDED);
            return;
        }
        EditArena.Outcome outcome = editArena.create(name.toLowerCase(Locale.ROOT), inWorld);
        report(sender, outcome);
        if (player != null && outcome instanceof EditArena.Outcome.Created created) {
            menus.openEditor(player, created.definition().id());
        }
    }

    @FromConfig(value = "set", fallbackName = "set", description = "Set one piece of one arena")
    @Permission("uxmparkour.admin.edit")
    public void set(
            Sender sender,
            @Arg("name") @SuggestUsing(SuggestionKeys.ARENA) String name,
            @Arg("piece") @SuggestUsing(SuggestionKeys.PIECE) String piece,
            @Arg(value = "value", greedy = true) String value) {
        String id = name.toLowerCase(Locale.ROOT);
        String wanted = piece.toLowerCase(Locale.ROOT);
        String written = value.strip();

        switch (wanted) {
            case "difficulty" -> report(sender, editArena.setDifficulty(id, written));
            case "theme" -> report(sender, editArena.setTheme(id, written));
            case "world" -> report(sender, editArena.setWorld(id, written));
            case "heading" -> setHeading(sender, id, written);
            default -> setPosition(sender, id, wanted, written);
        }
    }

    @FromConfig(
            value = "show",
            fallbackName = "show",
            description = "Print every piece of one arena, one per line, set or not")
    @Permission("uxmparkour.admin.list")
    public void show(Sender sender, @Arg("name") @SuggestUsing(SuggestionKeys.ARENA) String name) {
        Optional<ArenaDefinition> found = editArena.find(name);
        if (found.isEmpty()) {
            messages.send(
                    sender.bukkit(), Keys.NO_SUCH_ARENA, Text.placeholder("arena", name.toLowerCase(Locale.ROOT)));
            return;
        }
        ArenaDefinition definition = found.get();
        messages.send(sender.bukkit(), Keys.ARENA_SHOW_HEADER, Text.placeholder("arena", definition.id()));
        line(sender, "world", definition.world());
        line(sender, "start", positionOf(definition, Piece.START));
        line(
                sender,
                "heading",
                definition.heading() == null ? "" : definition.heading().name().toLowerCase(Locale.ROOT));
        line(sender, "corner1", positionOf(definition, Piece.CORNER_ONE));
        line(sender, "corner2", positionOf(definition, Piece.CORNER_TWO));
        line(sender, "difficulty", definition.difficulty());
        line(sender, "theme", definition.theme());
        line(sender, "enabled", String.valueOf(definition.enabled()));
        definition.fault().ifPresent(fault -> messages.send(sender.bukkit(), Keys.of(fault)));
    }

    @FromConfig(value = "enable", fallbackName = "enable", description = "Open the arena to players")
    @Permission("uxmparkour.admin.edit")
    public void enable(Sender sender, @Arg("name") @SuggestUsing(SuggestionKeys.ARENA) String name) {
        reportToggle(sender, editArena.enable(name), Keys.ARENA_OPENED);
    }

    @FromConfig(
            value = "disable",
            fallbackName = "disable",
            description = "Shut the arena, so nobody joins it while it is being changed")
    @Permission("uxmparkour.admin.edit")
    public void disable(Sender sender, @Arg("name") @SuggestUsing(SuggestionKeys.ARENA) String name) {
        endRun.endEverything(EndRun.Reason.SHUTDOWN);
        reportToggle(sender, editArena.disable(name), Keys.ARENA_SHUT);
    }

    @FromConfig(
            value = "edit",
            fallbackName = "edit",
            description = "Open the editor for one arena, or the list when no arena is named")
    @Permission("uxmparkour.admin.edit")
    @PlayerOnly
    public void edit(
            Sender sender, @Arg(value = "name", optional = true) @SuggestUsing(SuggestionKeys.ARENA) String name) {
        Player player = sender.player().orElseThrow();
        if (name.isBlank()) {
            menus.openList(player);
            return;
        }
        String id = name.toLowerCase(Locale.ROOT);
        if (editArena.find(id).isEmpty()) {
            messages.send(player, Keys.NO_SUCH_ARENA, Text.placeholder("arena", id));
            return;
        }
        menus.openEditor(player, id);
    }

    @FromConfig(value = "delete", fallbackName = "delete", description = "Delete an arena")
    @Permission("uxmparkour.admin.delete")
    public void delete(Sender sender, @Arg("name") @SuggestUsing(SuggestionKeys.ARENA) String name) {
        endRun.endEverything(EndRun.Reason.SHUTDOWN);
        String id = name.toLowerCase(Locale.ROOT);
        boolean deleted = arenas.delete(id);
        messages.send(
                sender.bukkit(), deleted ? Keys.ARENA_DELETED : Keys.NO_SUCH_ARENA, Text.placeholder("arena", id));
    }

    @Subcommand("")
    @Permission("uxmparkour.admin.list")
    public void root(Sender sender) {
        list(sender);
    }

    @FromConfig(
            value = "list",
            fallbackName = "list",
            description = "Every arena, as a menu for a player and as a line for the console")
    @Permission("uxmparkour.admin.list")
    public void list(Sender sender) {
        List<ArenaDefinition> all = arenas.definitions();
        Optional<Player> player = sender.player();
        if (player.isPresent() && !all.isEmpty()) {
            menus.openList(player.get());
            return;
        }
        if (all.isEmpty()) {
            messages.send(sender.bukkit(), Keys.ARENA_LIST_EMPTY);
            return;
        }
        String names = all.stream().map(AdminCommand::describe).collect(Collectors.joining(", "));
        messages.send(sender.bukkit(), Keys.ARENA_LIST, Text.placeholder("arenas", names));
    }

    @FromConfig(value = "tp", fallbackName = "tp", description = "Stand at the start block of an arena")
    @Permission("uxmparkour.admin.tp")
    @PlayerOnly
    @SuppressWarnings("FutureReturnValueIgnored")
    public void teleport(Sender sender, @Arg("name") @SuggestUsing(SuggestionKeys.ARENA) String name) {
        Player player = sender.player().orElseThrow();
        Optional<ArenaDefinition> found = editArena.find(name);
        String id = name.toLowerCase(Locale.ROOT);
        if (found.isEmpty()) {
            messages.send(player, Keys.NO_SUCH_ARENA, Text.placeholder("arena", id));
            return;
        }
        ArenaDefinition definition = found.get();
        @Nullable BlockPosition start = definition.start();
        if (start == null) {
            messages.send(player, Keys.ARENA_NO_START, Text.placeholder("arena", id));
            return;
        }
        @Nullable World world = player.getServer().getWorld(definition.world());
        if (world == null) {
            messages.send(player, Keys.ARENA_WORLD_MISSING, Text.placeholder("world", definition.world()));
            return;
        }
        player.teleportAsync(new Location(world, start.x() + 0.5d, start.y() + 1.0d, start.z() + 0.5d));
        messages.send(player, Keys.ARENA_TELEPORTED, Text.placeholder("arena", id));
    }

    private void setHeading(Sender sender, String id, String written) {
        if (HERE.equalsIgnoreCase(written)) {
            Optional<Player> player = sender.player();
            if (player.isEmpty()) {
                messages.send(sender.bukkit(), Keys.ARENA_HERE_NEEDS_A_PLAYER);
                return;
            }
            report(
                    sender,
                    editArena.setHeading(id, headingOf(standingAt(player.get()).getYaw())));
            return;
        }
        Optional<Direction> heading = directionOf(written);
        if (heading.isEmpty()) {
            messages.send(sender.bukkit(), Keys.ARENA_REJECTED, Text.placeholder("reason", written));
            return;
        }
        report(sender, editArena.setHeading(id, heading.get()));
    }

    private void setPosition(Sender sender, String id, String piece, String written) {
        Optional<Piece> wanted = Piece.of(piece);
        if (wanted.isEmpty() || wanted.get() == Piece.HEADING) {
            messages.send(sender.bukkit(), Keys.ARENA_NO_SUCH_PIECE, Text.placeholder("piece", piece));
            return;
        }
        if (HERE.equalsIgnoreCase(written)) {
            Optional<Player> player = sender.player();
            if (player.isEmpty()) {
                messages.send(sender.bukkit(), Keys.ARENA_HERE_NEEDS_A_PLAYER);
                return;
            }
            Player standing = player.get();
            report(
                    sender,
                    editArena.setPosition(
                            id, wanted.get(), standing.getWorld().getName(), blockUnder(standingAt(standing))));
            return;
        }
        Optional<BlockPosition> at = positionOf(written);
        if (at.isEmpty()) {
            messages.send(sender.bukkit(), Keys.ARENA_REJECTED, Text.placeholder("reason", written));
            return;
        }
        Optional<ArenaDefinition> definition = editArena.find(id);
        if (definition.isEmpty()) {
            messages.send(sender.bukkit(), Keys.NO_SUCH_ARENA, Text.placeholder("arena", id));
            return;
        }
        report(sender, editArena.setPosition(id, wanted.get(), definition.get().world(), at.get()));
    }

    private void report(Sender sender, EditArena.Outcome outcome) {
        switch (outcome) {
            case EditArena.Outcome.Created created ->
                messages.send(
                        sender.bukkit(),
                        Keys.ARENA_CREATED,
                        Text.placeholder("arena", created.definition().id()));
            case EditArena.Outcome.Updated updated -> {
                List<Piece> missing = updated.definition().missing();
                if (missing.isEmpty()) {
                    messages.send(
                            sender.bukkit(),
                            updated.definition().enabled() ? Keys.ARENA_SAVED : Keys.ARENA_READY,
                            Text.placeholder("arena", updated.definition().id()));
                } else {
                    messages.send(
                            sender.bukkit(),
                            Keys.ARENA_EDIT_UPDATED,
                            Text.placeholder("arena", updated.definition().id()),
                            Text.placeholder("missing", named(missing)));
                }
            }
            case EditArena.Outcome.Unknown unknown ->
                messages.send(sender.bukkit(), Keys.NO_SUCH_ARENA, Text.placeholder("arena", unknown.id()));
            case EditArena.Outcome.Exists exists ->
                messages.send(sender.bukkit(), Keys.ARENA_EXISTS, Text.placeholder("arena", exists.id()));
            case EditArena.Outcome.Rejected rejected ->
                messages.send(sender.bukkit(), Keys.ARENA_REJECTED, Text.placeholder("reason", rejected.value()));
            case EditArena.Outcome.NotReady notReady ->
                messages.send(
                        sender.bukkit(), Keys.ARENA_INCOMPLETE, Text.placeholder("missing", named(notReady.missing())));
            case EditArena.Outcome.Shut shut -> {
                List<Piece> missing = shut.definition().missing();
                if (missing.isEmpty()) {
                    messages.send(
                            sender.bukkit(),
                            Keys.ARENA_SHUT_FAULT,
                            Text.placeholder("arena", shut.definition().id()));
                    shut.definition().fault().ifPresent(fault -> messages.send(sender.bukkit(), Keys.of(fault)));
                } else {
                    messages.send(
                            sender.bukkit(),
                            Keys.ARENA_SHUT_INCOMPLETE,
                            Text.placeholder("arena", shut.definition().id()),
                            Text.placeholder("missing", named(missing)));
                }
            }
            case EditArena.Outcome.Illegal illegal -> messages.send(sender.bukkit(), Keys.of(illegal.fault()));
        }
    }

    private void reportToggle(Sender sender, EditArena.Outcome outcome, Keys done) {
        if (outcome instanceof EditArena.Outcome.Updated updated) {
            messages.send(
                    sender.bukkit(),
                    done,
                    Text.placeholder("arena", updated.definition().id()));
            return;
        }
        report(sender, outcome);
    }

    private void line(Sender sender, String piece, String value) {
        messages.send(
                sender.bukkit(),
                value.isBlank() ? Keys.ARENA_SHOW_UNSET : Keys.ARENA_SHOW_LINE,
                Text.placeholder("piece", piece),
                Text.placeholder("setting", value));
    }

    private static String named(List<Piece> missing) {
        return missing.stream().map(Piece::id).collect(Collectors.joining(", "));
    }

    private static String describe(ArenaDefinition definition) {
        if (!definition.missing().isEmpty()) {
            return definition.id() + " (incomplete)";
        }
        return definition.id() + (definition.enabled() ? " (open)" : " (shut)");
    }

    private static String positionOf(ArenaDefinition definition, Piece piece) {
        return definition
                .position(piece)
                .map(at -> at.x() + " " + at.y() + " " + at.z())
                .orElse("");
    }

    private static Optional<BlockPosition> positionOf(String written) {
        StringTokenizer parts = new StringTokenizer(written);
        if (parts.countTokens() != 3) {
            return Optional.empty();
        }
        try {
            return Optional.of(new BlockPosition(
                    Integer.parseInt(parts.nextToken()),
                    Integer.parseInt(parts.nextToken()),
                    Integer.parseInt(parts.nextToken())));
        } catch (NumberFormatException notNumbers) {
            return Optional.empty();
        }
    }

    private static Optional<Direction> directionOf(String written) {
        for (Direction direction : Direction.values()) {
            if (direction.name().equalsIgnoreCase(written)) {
                return Optional.of(direction);
            }
        }
        return Optional.empty();
    }

    private static Location standingAt(Player player) {
        @Nullable Location where = player.getLocation();
        return where == null ? new Location(player.getWorld(), 0.0d, 0.0d, 0.0d) : where;
    }

    private static BlockPosition blockUnder(Location where) {
        return new BlockPosition(where.getBlockX(), where.getBlockY() - 1, where.getBlockZ());
    }

    private static Direction headingOf(float yaw) {
        int quarter = Math.floorMod(Math.round(yaw / 90.0f), 4);
        return switch (quarter) {
            case 0 -> Direction.SOUTH;
            case 1 -> Direction.WEST;
            case 2 -> Direction.NORTH;
            default -> Direction.EAST;
        };
    }

    @FromConfig(
            value = "doctor",
            fallbackName = "doctor",
            description = "Say how this plugin is, in one line per thing that can be wrong")
    @Permission("uxmparkour.admin.doctor")
    public void doctor(Sender sender) {
        messages.send(sender.bukkit(), Keys.DOCTOR_HEADER);
        scheduler.async(() -> say(sender, HealthReport.run(health.get())));
    }

    private void say(Sender sender, HealthReport report) {
        for (HealthReport.Entry entry : report.entries()) {
            messages.send(
                    sender.bukkit(),
                    switch (entry.result().status()) {
                        case OK -> Keys.DOCTOR_OK;
                        case WARN -> Keys.DOCTOR_WARN;
                        case FAIL -> Keys.DOCTOR_FAIL;
                    },
                    Text.placeholder("check", entry.name()),
                    Text.placeholder("said", entry.result().message()));
        }
        messages.send(sender.bukkit(), report.hasFailure() ? Keys.DOCTOR_UNWELL : Keys.DOCTOR_WELL);
    }
}
