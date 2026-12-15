package com.uxplima.parkour.adapter.inbound.gui;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import com.uxplima.parkour.application.EditArena;
import com.uxplima.parkour.application.EndRun;
import com.uxplima.parkour.application.message.Keys;
import com.uxplima.parkour.application.port.ArenaRepository;
import com.uxplima.parkour.domain.ArenaDefinition;
import com.uxplima.parkour.domain.ArenaDefinition.Piece;
import com.uxplima.uxmlib.gui.input.InputResult;
import com.uxplima.uxmlib.gui.input.InputType;
import com.uxplima.uxmlib.gui.input.PlayerInput;
import com.uxplima.uxmlib.gui.style.Lore;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;

public final class ArenaListMenu {

    public static final String MENU = "arenas";

    private static final String SOURCE_ARENAS = "parkour:arenas";

    private static final String ACTION_EDIT = "parkour:edit-arena";
    private static final String ACTION_DELETE = "parkour:delete-arena";
    private static final String ACTION_CREATE = "parkour:new-arena";

    private static final String PLACEHOLDER_ID = "arena";
    private static final String PLACEHOLDER_ICON = "arena_icon";
    private static final String PLACEHOLDER_OPEN = "arena_open";
    private static final String PLACEHOLDER_TILE = "tile_arena";
    private static final String PLACEHOLDER_CREATE_TILE = "tile_create";

    private static final String ICON = "icon-";

    private final Windows windows;
    private final ArenaRepository arenas;
    private final EditArena editArena;
    private final EndRun endRun;
    private final PlayerInput input;
    private final Messages messages;
    private final Styler styler;

    private volatile BiConsumer<Player, String> openEditor = (player, arena) -> {};

    public ArenaListMenu(
            MenuBindings bindings,
            Windows windows,
            ArenaRepository arenas,
            EditArena editArena,
            EndRun endRun,
            PlayerInput input,
            Messages messages,
            Styler styler) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.arenas = Objects.requireNonNull(arenas, "arenas");
        this.editArena = Objects.requireNonNull(editArena, "editArena");
        this.endRun = Objects.requireNonNull(endRun, "endRun");
        this.input = Objects.requireNonNull(input, "input");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.styler = Objects.requireNonNull(styler, "styler");
        Objects.requireNonNull(bindings, "bindings");

        bindings.list(SOURCE_ARENAS, context -> arenas.definitions());
        bindings.action(
                ACTION_EDIT,
                context -> openEditor.accept(
                        context.player(), arena(context.context()).id()));
        bindings.action(ACTION_DELETE, this::delete);
        bindings.action(ACTION_CREATE, this::askForAName);
        bindings.placeholder(PLACEHOLDER_ID, context -> arena(context).id());
        bindings.placeholder(PLACEHOLDER_ICON, context -> named(context, ICON));
        bindings.placeholder(
                PLACEHOLDER_OPEN, context -> String.valueOf(arena(context).enabled()));
        bindings.placeholder(PLACEHOLDER_TILE, this::arenaTile);
        bindings.placeholder(PLACEHOLDER_CREATE_TILE, this::createTile);
    }

    public void editorOpensWith(BiConsumer<Player, String> opener) {
        this.openEditor = Objects.requireNonNull(opener, "opener");
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, MENU, null);
    }

    private void delete(MenuActionContext context) {
        String id = arena(context.context()).id();
        endRun.endEverything(EndRun.Reason.SHUTDOWN);
        arenas.delete(id);
        messages.send(context.player(), Keys.ARENA_DELETED, Text.placeholder("arena", id));
        context.control().refresh();
    }

    private void askForAName(MenuActionContext context) {
        Player player = context.player();
        player.closeInventory();
        input.open(
                player,
                InputType.ANVIL,
                messages.render(player, Keys.ARENA_NAME_PROMPT),
                result -> onNamed(player, result));
    }

    private void onNamed(Player player, InputResult result) {
        if (!(result instanceof InputResult.Submitted submitted)) {
            open(player);
            return;
        }
        String name = submitted.text().strip();
        switch (editArena.create(name, player.getWorld().getName())) {
            case EditArena.Outcome.Created created ->
                openEditor.accept(player, created.definition().id());
            case EditArena.Outcome.Exists exists -> {
                messages.send(player, Keys.ARENA_EXISTS, Text.placeholder("arena", exists.id()));
                open(player);
            }
            default -> {
                messages.send(player, Keys.ARENA_REJECTED, Text.placeholder("reason", name));
                open(player);
            }
        }
    }

    private String arenaTile(MenuContext context) {
        Player viewer = context.viewer();
        ArenaDefinition definition = arena(context);
        Component lore = Lore.of(styler.theme())
                .crumb(messages.render(viewer, Keys.MENU_ADMIN_ARENA_CRUMB))
                .description(
                        messages.render(viewer, Keys.MENU_LORE_DESCRIPTION),
                        messages.render(viewer, Keys.MENU_ADMIN_ARENA_DESCRIPTION))
                .details(messages.render(viewer, Keys.MENU_LORE_DETAILS))
                .status(messages.render(viewer, Keys.MENU_ADMIN_STATE_LABEL), state(viewer, definition))
                .action(messages.render(viewer, Keys.MENU_ADMIN_ARENA_ACTION))
                .build();
        return Tooltips.of(lore);
    }

    private String createTile(MenuContext context) {
        Player viewer = context.viewer();
        Component lore = Lore.of(styler.theme())
                .description(
                        messages.render(viewer, Keys.MENU_LORE_DESCRIPTION),
                        messages.render(viewer, Keys.MENU_ADMIN_CREATE_DESCRIPTION))
                .action(messages.render(viewer, Keys.MENU_ADMIN_CREATE_ACTION))
                .build();
        return Tooltips.of(lore);
    }

    Component state(Player viewer, ArenaDefinition definition) {
        List<Piece> missing = definition.missing();
        Keys key = !missing.isEmpty()
                ? Keys.MENU_ADMIN_STATE_INCOMPLETE
                : definition.enabled() ? Keys.MENU_ADMIN_STATE_OPEN : Keys.MENU_ADMIN_STATE_SHUT;
        return messages.render(viewer, key, Text.placeholder("missing", listed(missing)));
    }

    private static String named(MenuContext context, String prefix) {
        return context.localPlaceholders().getOrDefault(prefix + stateOf(arena(context)), "");
    }

    static String stateOf(ArenaDefinition definition) {
        if (!definition.missing().isEmpty()) {
            return "incomplete";
        }
        return definition.enabled() ? "open" : "shut";
    }

    static String listed(List<Piece> missing) {
        return missing.stream()
                .map(Piece::id)
                .reduce((one, two) -> one + ", " + two)
                .orElse("");
    }

    static ArenaDefinition arena(MenuContext context) {
        Object entry = context.entry().orElse(null);
        return entry instanceof ArenaDefinition definition ? definition : context.subject(ArenaDefinition.class);
    }
}
