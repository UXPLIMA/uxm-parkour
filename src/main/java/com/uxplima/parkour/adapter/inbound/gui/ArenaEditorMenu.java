package com.uxplima.parkour.adapter.inbound.gui;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import com.uxplima.parkour.adapter.outbound.PluginSettings;
import com.uxplima.parkour.application.ArenaMarks;
import com.uxplima.parkour.application.EditArena;
import com.uxplima.parkour.application.message.Keys;
import com.uxplima.parkour.domain.ArenaDefinition;
import com.uxplima.parkour.domain.ArenaDefinition.Piece;
import com.uxplima.parkour.domain.BlockPosition;
import com.uxplima.parkour.domain.Difficulty;
import com.uxplima.parkour.domain.Direction;
import com.uxplima.parkour.domain.Theme;
import com.uxplima.uxmlib.gui.style.Lore;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import org.jspecify.annotations.Nullable;

public final class ArenaEditorMenu {

    public static final String MENU = "arena-editor";

    private static final List<String> PIECES = List.of("start", "heading", "corner1", "corner2", "difficulty", "theme");

    private static final String SOURCE_PIECES = "parkour:pieces";

    private static final String ACTION_SET = "parkour:set-piece";
    private static final String ACTION_PICK = "parkour:pick-piece";
    private static final String ACTION_TOGGLE = "parkour:toggle-arena";

    private static final String PLACEHOLDER_TITLE = "editor_title";
    private static final String PLACEHOLDER_PIECE = "piece";
    private static final String PLACEHOLDER_PIECE_ICON = "piece_icon";
    private static final String PLACEHOLDER_PIECE_SET = "piece_set";
    private static final String PLACEHOLDER_PIECE_TILE = "tile_piece";
    private static final String PLACEHOLDER_TOGGLE_TILE = "tile_toggle";
    private static final String PLACEHOLDER_BACK_TILE = "tile_back";

    private static final String ICON = "icon-";

    private final Windows windows;
    private final PluginSettings settings;
    private final EditArena editArena;
    private final ArenaMarks marks;
    private final ArenaListMenu list;
    private final Messages messages;
    private final Styler styler;

    public ArenaEditorMenu(
            MenuBindings bindings,
            Windows windows,
            PluginSettings settings,
            EditArena editArena,
            ArenaMarks marks,
            ArenaListMenu list,
            Messages messages,
            Styler styler) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.editArena = Objects.requireNonNull(editArena, "editArena");
        this.marks = Objects.requireNonNull(marks, "marks");
        this.list = Objects.requireNonNull(list, "list");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.styler = Objects.requireNonNull(styler, "styler");
        Objects.requireNonNull(bindings, "bindings");

        bindings.list(SOURCE_PIECES, context -> PIECES);
        bindings.action(ACTION_SET, context -> click(context, false));
        bindings.action(ACTION_PICK, context -> click(context, true));
        bindings.action(ACTION_TOGGLE, this::toggle);
        bindings.placeholder(PLACEHOLDER_TITLE, this::title);
        bindings.placeholder(PLACEHOLDER_PIECE, ArenaEditorMenu::piece);
        bindings.placeholder(
                PLACEHOLDER_PIECE_ICON, context -> context.localPlaceholders().getOrDefault(ICON + piece(context), ""));
        bindings.placeholder(
                PLACEHOLDER_PIECE_SET, context -> String.valueOf(!value(context).isBlank()));
        bindings.placeholder(PLACEHOLDER_PIECE_TILE, this::pieceTile);
        bindings.placeholder(PLACEHOLDER_TOGGLE_TILE, this::toggleTile);
        bindings.placeholder(PLACEHOLDER_BACK_TILE, this::backTile);
    }

    public void open(Player player, String arenaId) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(arenaId, "arenaId");
        Optional<ArenaDefinition> found = editArena.find(arenaId);
        if (found.isEmpty()) {
            messages.send(player, Keys.NO_SUCH_ARENA, Text.placeholder("arena", arenaId));
            list.open(player);
            return;
        }
        windows.open(player, MENU, found.get());
    }

    private void click(MenuActionContext context, boolean askForABlock) {
        Player player = context.player();
        String arenaId = ArenaListMenu.arena(context.context()).id();
        String piece = piece(context.context());
        switch (piece) {
            case "start", "corner1", "corner2" -> {
                Piece wanted = Piece.of(piece).orElseThrow();
                if (askForABlock) {
                    player.closeInventory();
                    marks.ask(player.getUniqueId(), arenaId, wanted);
                    messages.send(player, Keys.ARENA_MARK_PROMPT, Text.placeholder("piece", piece));
                    return;
                }
                editArena.setPosition(arenaId, wanted, player.getWorld().getName(), blockUnder(player));
                messages.send(player, Keys.ARENA_MARK_DONE, Text.placeholder("piece", piece));
                reopen(player, arenaId);
            }
            case "heading" -> {
                editArena.setHeading(arenaId, headingOf(player));
                reopen(player, arenaId);
            }
            case "difficulty" -> {
                editArena.setDifficulty(arenaId, nextDifficulty(arenaId));
                reopen(player, arenaId);
            }
            case "theme" -> {
                editArena.setTheme(arenaId, nextTheme(arenaId));
                reopen(player, arenaId);
            }
            default -> reopen(player, arenaId);
        }
    }

    private void toggle(MenuActionContext context) {
        Player player = context.player();
        ArenaDefinition definition = ArenaListMenu.arena(context.context());
        EditArena.Outcome outcome =
                definition.enabled() ? editArena.disable(definition.id()) : editArena.enable(definition.id());
        if (outcome instanceof EditArena.Outcome.NotReady notReady) {
            messages.send(
                    player,
                    Keys.ARENA_INCOMPLETE,
                    Text.placeholder("missing", ArenaListMenu.listed(notReady.missing())));
        } else if (outcome instanceof EditArena.Outcome.Illegal illegal) {
            messages.send(player, Keys.of(illegal.fault()));
        }
        reopen(player, definition.id());
    }

    private void reopen(Player player, String arenaId) {
        open(player, arenaId);
    }

    private String title(MenuContext context) {
        return Tooltips.line(messages.render(
                context.viewer(),
                Keys.MENU_ADMIN_EDITOR_TITLE,
                Text.placeholder("arena", ArenaListMenu.arena(context).id())));
    }

    private String pieceTile(MenuContext context) {
        Player viewer = context.viewer();
        String piece = piece(context);
        String value = value(context);
        Component lore = Lore.of(styler.theme())
                .crumb(messages.render(viewer, Keys.MENU_ADMIN_PIECE_CRUMB))
                .description(
                        messages.render(viewer, Keys.MENU_LORE_DESCRIPTION),
                        messages.render(viewer, descriptionKey(piece)))
                .details(messages.render(viewer, Keys.MENU_LORE_DETAILS))
                .status(
                        messages.render(viewer, Keys.MENU_ADMIN_PIECE_LABEL),
                        value.isBlank() ? messages.render(viewer, Keys.MENU_ADMIN_PIECE_UNSET) : Component.text(value))
                .action(messages.render(viewer, actionKey(piece)))
                .build();
        return Tooltips.of(lore);
    }

    private String toggleTile(MenuContext context) {
        Player viewer = context.viewer();
        ArenaDefinition definition = ArenaListMenu.arena(context);
        boolean ready = definition.missing().isEmpty() && definition.fault().isEmpty();
        Keys action = !ready
                ? Keys.MENU_ADMIN_TOGGLE_BLOCKED
                : definition.enabled() ? Keys.MENU_ADMIN_TOGGLE_OPEN : Keys.MENU_ADMIN_TOGGLE_SHUT;
        Component lore = Lore.of(styler.theme())
                .crumb(messages.render(viewer, Keys.MENU_ADMIN_ARENA_CRUMB))
                .description(
                        messages.render(viewer, Keys.MENU_LORE_DESCRIPTION),
                        messages.render(viewer, Keys.MENU_ADMIN_TOGGLE_DESCRIPTION))
                .details(messages.render(viewer, Keys.MENU_LORE_DETAILS))
                .status(messages.render(viewer, Keys.MENU_ADMIN_STATE_LABEL), list.state(viewer, definition))
                .action(messages.render(viewer, action))
                .build();
        return Tooltips.of(lore);
    }

    private String backTile(MenuContext context) {
        Player viewer = context.viewer();
        Component lore = Lore.of(styler.theme())
                .crumb(messages.render(viewer, Keys.MENU_ADMIN_ARENA_CRUMB))
                .description(
                        messages.render(viewer, Keys.MENU_LORE_DESCRIPTION),
                        messages.render(viewer, Keys.MENU_ADMIN_BACK_DESCRIPTION))
                .action(messages.render(viewer, Keys.MENU_ADMIN_BACK_ACTION))
                .build();
        return Tooltips.of(lore);
    }

    private String nextDifficulty(String arenaId) {
        List<Difficulty> all = settings.difficulties();
        String current =
                editArena.find(arenaId).map(ArenaDefinition::difficulty).orElse("");
        return next(all.stream().map(Difficulty::id).toList(), current);
    }

    private String nextTheme(String arenaId) {
        List<Theme> all = settings.themes();
        String current = editArena.find(arenaId).map(ArenaDefinition::theme).orElse("");
        return next(all.stream().map(Theme::id).toList(), current);
    }

    private static String next(List<String> all, String current) {
        if (all.isEmpty()) {
            return current;
        }
        int at = all.indexOf(current);
        return all.get((at + 1) % all.size());
    }

    private static String value(MenuContext context) {
        ArenaDefinition definition = ArenaListMenu.arena(context);
        return switch (piece(context)) {
            case "start" -> written(definition.start());
            case "corner1" -> written(definition.cornerOne());
            case "corner2" -> written(definition.cornerTwo());
            case "heading" ->
                definition.heading() == null ? "" : definition.heading().name().toLowerCase(Locale.ROOT);
            case "difficulty" -> definition.difficulty();
            case "theme" -> definition.theme();
            default -> "";
        };
    }

    private static String written(@Nullable BlockPosition position) {
        return position == null ? "" : position.x() + " " + position.y() + " " + position.z();
    }

    private static Keys descriptionKey(String piece) {
        return switch (piece) {
            case "start" -> Keys.MENU_ADMIN_PIECE_START_DESCRIPTION;
            case "heading" -> Keys.MENU_ADMIN_PIECE_HEADING_DESCRIPTION;
            case "corner1" -> Keys.MENU_ADMIN_PIECE_CORNER1_DESCRIPTION;
            case "corner2" -> Keys.MENU_ADMIN_PIECE_CORNER2_DESCRIPTION;
            case "difficulty" -> Keys.MENU_ADMIN_PIECE_DIFFICULTY_DESCRIPTION;
            default -> Keys.MENU_ADMIN_PIECE_THEME_DESCRIPTION;
        };
    }

    private static Keys actionKey(String piece) {
        return switch (piece) {
            case "start", "corner1", "corner2" -> Keys.MENU_ADMIN_ACTION_HERE;
            case "heading" -> Keys.MENU_ADMIN_ACTION_LOOK;
            default -> Keys.MENU_ADMIN_ACTION_NEXT;
        };
    }

    private static BlockPosition blockUnder(Player player) {
        @Nullable Location where = player.getLocation();
        Location at = where == null ? new Location(player.getWorld(), 0.0d, 0.0d, 0.0d) : where;
        return new BlockPosition(at.getBlockX(), at.getBlockY() - 1, at.getBlockZ());
    }

    private static Direction headingOf(Player player) {
        @Nullable Location where = player.getLocation();
        float yaw = where == null ? 0.0f : where.getYaw();
        int quarter = Math.floorMod(Math.round(yaw / 90.0f), 4);
        return switch (quarter) {
            case 0 -> Direction.SOUTH;
            case 1 -> Direction.WEST;
            case 2 -> Direction.NORTH;
            default -> Direction.EAST;
        };
    }

    private static String piece(MenuContext context) {
        return context.entry().orElse("") instanceof String piece ? piece : "";
    }
}
