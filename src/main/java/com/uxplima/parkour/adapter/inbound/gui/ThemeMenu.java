package com.uxplima.parkour.adapter.inbound.gui;

import java.util.Objects;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import com.uxplima.parkour.adapter.outbound.PluginSettings;
import com.uxplima.parkour.application.ChoosePreference;
import com.uxplima.parkour.application.message.Keys;
import com.uxplima.parkour.application.port.ProfileRepository;
import com.uxplima.parkour.domain.Theme;
import com.uxplima.uxmlib.gui.style.Lore;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;

public final class ThemeMenu {

    public static final String MENU = "themes";

    private static final String SOURCE_THEMES = "parkour:themes";

    private static final String ACTION_CHOOSE = "parkour:choose-theme";

    private static final String PLACEHOLDER_ID = "theme";
    private static final String PLACEHOLDER_ICON = "theme_icon";
    private static final String PLACEHOLDER_WORN = "theme_worn";
    private static final String PLACEHOLDER_TILE = "tile_theme";

    private final Windows windows;
    private final ProfileRepository profiles;
    private final ChoosePreference preferences;
    private final Messages messages;
    private final Styler styler;

    public ThemeMenu(
            MenuBindings bindings,
            Windows windows,
            PluginSettings settings,
            ProfileRepository profiles,
            ChoosePreference preferences,
            Messages messages,
            Styler styler) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.preferences = Objects.requireNonNull(preferences, "preferences");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.styler = Objects.requireNonNull(styler, "styler");
        Objects.requireNonNull(settings, "settings");
        Objects.requireNonNull(bindings, "bindings");

        bindings.list(SOURCE_THEMES, context -> settings.themes());
        bindings.action(ACTION_CHOOSE, this::choose);
        bindings.placeholder(PLACEHOLDER_ID, context -> theme(context).id());
        bindings.placeholder(PLACEHOLDER_ICON, context -> theme(context).icon());
        bindings.placeholder(PLACEHOLDER_WORN, context -> String.valueOf(worn(context)));
        bindings.placeholder(PLACEHOLDER_TILE, this::tile);
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, MENU, null);
    }

    private void choose(MenuActionContext context) {
        Player player = context.player();
        Theme chosen = theme(context.context());
        switch (preferences.theme(player.getUniqueId(), chosen.id())) {
            case ChoosePreference.Outcome.Chosen picked ->
                messages.send(player, Keys.THEME_CHOSEN, Text.placeholder("theme", picked.id()));
            case ChoosePreference.Outcome.NoSuchOption unknown ->
                messages.send(player, Keys.THEME_UNKNOWN, Text.placeholder("theme", unknown.id()));
            case ChoosePreference.Outcome.Cleared ignored -> messages.send(player, Keys.PREFERENCES_CLEARED);
        }
    }

    private String tile(MenuContext context) {
        Player viewer = context.viewer();
        boolean active = worn(context);
        Component lore = Lore.of(styler.theme())
                .crumb(messages.render(viewer, Keys.MENU_THEME_CRUMB))
                .description(
                        messages.render(viewer, Keys.MENU_LORE_DESCRIPTION),
                        messages.render(viewer, Keys.MENU_THEME_DESCRIPTION))
                .details(messages.render(viewer, Keys.MENU_LORE_DETAILS))
                .status(
                        messages.render(viewer, Keys.MENU_THEME_STATE_LABEL),
                        messages.render(viewer, active ? Keys.MENU_THEME_STATE_ACTIVE : Keys.MENU_THEME_STATE_FREE))
                .action(messages.render(viewer, active ? Keys.MENU_THEME_ACTION_ACTIVE : Keys.MENU_THEME_ACTION_SELECT))
                .build();
        return Tooltips.of(lore);
    }

    private boolean worn(MenuContext context) {
        return theme(context)
                .id()
                .equals(profiles.find(context.viewer().getUniqueId()).theme());
    }

    private static Theme theme(MenuContext context) {
        return context.entry(Theme.class);
    }
}
