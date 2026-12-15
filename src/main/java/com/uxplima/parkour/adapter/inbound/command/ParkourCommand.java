package com.uxplima.parkour.adapter.inbound.command;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;

import com.uxplima.parkour.adapter.inbound.gui.ThemeMenu;
import com.uxplima.parkour.application.ChoosePreference;
import com.uxplima.parkour.application.EndRun;
import com.uxplima.parkour.application.RestartRun;
import com.uxplima.parkour.application.StartRun;
import com.uxplima.parkour.application.message.Keys;
import com.uxplima.parkour.application.port.ProfileRepository;
import com.uxplima.parkour.domain.BoardKind;
import com.uxplima.parkour.domain.ParkourProfile;
import com.uxplima.uxmlib.board.BoardPeriod;
import com.uxplima.uxmlib.board.Leaderboard;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageNames;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import com.uxplima.uxmlib.text.message.Messages;

@FromConfig(value = ParkourCommand.KEY, fallbackName = "parkour", description = "Play the endless parkour")
public final class ParkourCommand {

    public static final String KEY = "parkour";

    private static final int TOP_SIZE = 10;

    private final StartRun startRun;
    private final EndRun endRun;
    private final RestartRun restartRun;
    private final ChoosePreference preferences;
    private final ProfileRepository profiles;
    private final Leaderboard leaderboard;
    private final ThemeMenu menu;
    private final Messages messages;
    private final LanguageChoices languageChoices;
    private final Supplier<LanguageSettings> languageSettings;

    public ParkourCommand(
            StartRun startRun,
            EndRun endRun,
            RestartRun restartRun,
            ChoosePreference preferences,
            ProfileRepository profiles,
            Leaderboard leaderboard,
            ThemeMenu menu,
            Messages messages,
            LanguageChoices languageChoices,
            Supplier<LanguageSettings> languageSettings) {
        this.startRun = Objects.requireNonNull(startRun, "startRun");
        this.endRun = Objects.requireNonNull(endRun, "endRun");
        this.restartRun = Objects.requireNonNull(restartRun, "restartRun");
        this.preferences = Objects.requireNonNull(preferences, "preferences");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.leaderboard = Objects.requireNonNull(leaderboard, "leaderboard");
        this.menu = Objects.requireNonNull(menu, "menu");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.languageChoices = Objects.requireNonNull(languageChoices, "languageChoices");
        this.languageSettings = Objects.requireNonNull(languageSettings, "languageSettings");
    }

    @Subcommand("")
    @Permission("uxmparkour.play")
    @PlayerOnly
    public void play(Sender sender) {
        join(sender, "");
    }

    @FromConfig(value = "join", fallbackName = "join", description = "Start a run")
    @Permission("uxmparkour.play")
    @PlayerOnly
    public void join(
            Sender sender, @Arg(value = "arena", optional = true) @SuggestUsing(SuggestionKeys.ARENA) String arena) {
        Player player = sender.player().orElseThrow();
        StartRun.Outcome outcome =
                arena.isBlank() ? startRun.run(player.getUniqueId()) : startRun.run(player.getUniqueId(), arena);
        report(player, outcome);
    }

    @FromConfig(value = "leave", fallbackName = "leave", description = "Stop the run you are on")
    @Permission("uxmparkour.play")
    @PlayerOnly
    public void leave(Sender sender) {
        Player player = sender.player().orElseThrow();
        switch (endRun.run(player.getUniqueId(), EndRun.Reason.LEFT)) {
            case EndRun.Outcome.Ended ended ->
                messages.send(player, Keys.LEFT, Text.placeholder("jumps", String.valueOf(ended.jumps())));
            case EndRun.Outcome.NotRunning ignored -> messages.send(player, Keys.NOT_RUNNING);
        }
    }

    @FromConfig(value = "restart", fallbackName = "restart", description = "Start the run again from the first jump")
    @Permission("uxmparkour.play")
    @PlayerOnly
    public void restart(Sender sender) {
        Player player = sender.player().orElseThrow();
        switch (restartRun.run(player.getUniqueId())) {
            case RestartRun.Outcome.Restarted restarted ->
                messages.send(
                        player, Keys.RESTARTED, Text.placeholder("jumps", String.valueOf(restarted.previousJumps())));
            case RestartRun.Outcome.NotRunning ignored -> messages.send(player, Keys.NOT_RUNNING);
            case RestartRun.Outcome.CouldNotStart failed -> report(player, failed.reason());
        }
    }

    @FromConfig(value = "themes", fallbackName = "themes", description = "The themes this server has")
    @Permission("uxmparkour.play")
    @PlayerOnly
    public void themes(Sender sender) {
        menu.open(sender.player().orElseThrow());
    }

    @FromConfig(value = "theme", fallbackName = "theme", description = "Choose the theme your runs are built from")
    @Permission("uxmparkour.play")
    @PlayerOnly
    public void theme(Sender sender, @Arg("theme") @SuggestUsing(SuggestionKeys.THEME) String theme) {
        Player player = sender.player().orElseThrow();
        switch (preferences.theme(player.getUniqueId(), theme.toLowerCase(Locale.ROOT))) {
            case ChoosePreference.Outcome.Chosen chosen ->
                messages.send(player, Keys.THEME_CHOSEN, Text.placeholder("theme", chosen.id()));
            case ChoosePreference.Outcome.NoSuchOption unknown ->
                messages.send(player, Keys.THEME_UNKNOWN, Text.placeholder("theme", unknown.id()));
            case ChoosePreference.Outcome.Cleared ignored -> messages.send(player, Keys.PREFERENCES_CLEARED);
        }
    }

    @FromConfig(value = "difficulty", fallbackName = "difficulty", description = "Choose how hard your runs are")
    @Permission("uxmparkour.play")
    @PlayerOnly
    public void difficulty(
            Sender sender, @Arg("difficulty") @SuggestUsing(SuggestionKeys.DIFFICULTY) String difficulty) {
        Player player = sender.player().orElseThrow();
        switch (preferences.difficulty(player.getUniqueId(), difficulty.toLowerCase(Locale.ROOT))) {
            case ChoosePreference.Outcome.Chosen chosen ->
                messages.send(player, Keys.DIFFICULTY_CHOSEN, Text.placeholder("difficulty", chosen.id()));
            case ChoosePreference.Outcome.NoSuchOption unknown ->
                messages.send(player, Keys.DIFFICULTY_UNKNOWN, Text.placeholder("difficulty", unknown.id()));
            case ChoosePreference.Outcome.Cleared ignored -> messages.send(player, Keys.PREFERENCES_CLEARED);
        }
    }

    @FromConfig(value = "stats", fallbackName = "stats", description = "Your best run, your jumps and your total")
    @Permission("uxmparkour.play")
    @PlayerOnly
    public void stats(Sender sender) {
        Player player = sender.player().orElseThrow();
        ParkourProfile profile = profiles.find(player.getUniqueId());
        messages.send(player, Keys.STATS_HEADER, Text.placeholder("player", player.getName()));
        messages.send(
                player,
                Keys.STATS_BEST,
                Text.placeholder("best", String.valueOf(profile.stats().bestRun())));
        messages.send(
                player,
                Keys.STATS_TOTAL_JUMPS,
                Text.placeholder("jumps", String.valueOf(profile.stats().totalJumps())));
        messages.send(
                player,
                Keys.STATS_TOTAL_RUNS,
                Text.placeholder("runs", String.valueOf(profile.stats().totalRuns())));
    }

    @FromConfig(value = "top", fallbackName = "top", description = "The leaderboard")
    @Permission("uxmparkour.play")
    public void top(
            Sender sender,
            @Arg(value = "board", optional = true, def = "best") @SuggestUsing(SuggestionKeys.BOARD) String board,
            @Arg(value = "period", optional = true, def = "alltime") @SuggestUsing(SuggestionKeys.PERIOD)
                    String period) {
        CommandSender who = sender.bukkit();
        Optional<BoardKind> kind = BoardKind.byWord(board.toLowerCase(Locale.ROOT));
        Optional<BoardPeriod> when = BoardPeriod.byWord(period.toLowerCase(Locale.ROOT));
        if (kind.isEmpty() || when.isEmpty()) {
            messages.send(who, Keys.TOP_UNKNOWN, Text.placeholder("board", board), Text.placeholder("period", period));
            return;
        }
        List<Leaderboard.Row> rows = IntStream.rangeClosed(1, TOP_SIZE)
                .mapToObj(place -> leaderboard.at(kind.get().board(), when.get(), place))
                .flatMap(Optional::stream)
                .toList();
        sendTop(who, kind.get(), when.get(), rows);
    }

    private void sendTop(CommandSender who, BoardKind board, BoardPeriod period, List<Leaderboard.Row> rows) {
        if (rows.isEmpty()) {
            messages.send(who, Keys.TOP_EMPTY);
            return;
        }
        messages.send(
                who,
                Keys.TOP_HEADER,
                Text.component("board", messages.render(who, boardName(board))),
                Text.component("period", messages.render(who, periodName(period))));
        for (int place = 0; place < rows.size(); place++) {
            Leaderboard.Row row = rows.get(place);
            messages.send(
                    who,
                    Keys.TOP_LINE,
                    Text.placeholder("rank", String.valueOf(place + 1)),
                    Text.placeholder("player", row.name()),
                    Text.placeholder("score", String.valueOf(row.score())));
        }
    }

    private static Keys boardName(BoardKind board) {
        return switch (board) {
            case BEST -> Keys.BOARD_BEST;
            case JUMPS -> Keys.BOARD_JUMPS;
            case RUNS -> Keys.BOARD_RUNS;
        };
    }

    private static Keys periodName(BoardPeriod period) {
        return switch (period) {
            case ALLTIME -> Keys.PERIOD_ALLTIME;
            case MONTHLY -> Keys.PERIOD_MONTHLY;
            case WEEKLY -> Keys.PERIOD_WEEKLY;
            case DAILY -> Keys.PERIOD_DAILY;
        };
    }

    private void report(Player player, StartRun.Outcome outcome) {
        switch (outcome) {
            case StartRun.Outcome.Started started ->
                messages.send(
                        player,
                        Keys.JOINED,
                        Text.placeholder("arena", started.session().arena().name()));
            case StartRun.Outcome.AlreadyRunning running ->
                messages.send(player, Keys.ALREADY_RUNNING, Text.placeholder("arena", running.arena()));
            case StartRun.Outcome.NoSuchArena missing ->
                messages.send(player, Keys.NO_SUCH_ARENA, Text.placeholder("arena", missing.name()));
            case StartRun.Outcome.NoArenas ignored -> messages.send(player, Keys.NO_ARENAS);
        }
    }

    @FromConfig(
            value = "lang",
            fallbackName = "lang",
            description = "Say what language this player reads, and what else this server has")
    @Permission("uxmparkour.language")
    @PlayerOnly
    public void language(Sender sender) {
        Player player = languagePlayer(sender);
        messages.send(
                player,
                Keys.LANGUAGE_CURRENT,
                Text.placeholder("language", LanguageNames.of(messages.localeOf(player))));
        messages.send(player, Keys.LANGUAGE_CHOICES, Text.component("languages", availableLanguages(player)));
    }

    @FromConfig(
            value = "lang-set",
            fallbackName = "lang set",
            description = "Read this plugin in one language, whatever the client is set to")
    @Permission("uxmparkour.language")
    @PlayerOnly
    public void setLanguage(Sender sender, @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        Optional<Locale> wanted = languageChoices.parse(language);
        if (wanted.isEmpty()) {
            messages.send(
                    player,
                    Keys.LANGUAGE_UNKNOWN,
                    Text.placeholder("input", language),
                    Text.component("languages", availableLanguages(player)));
            return;
        }
        Locale locale = wanted.get();
        if (locale.equals(messages.localeOf(player))) {
            messages.send(player, Keys.LANGUAGE_ALREADY, Text.placeholder("language", LanguageNames.of(locale)));
            return;
        }
        languageChoices.choose(player.getUniqueId(), locale);
        messages.send(player, Keys.LANGUAGE_CHANGED, Text.placeholder("language", LanguageNames.of(locale)));
    }

    @FromConfig(
            value = "lang-reset",
            fallbackName = "lang reset",
            description = "Follow the client again, as a player who never chose anything does")
    @Permission("uxmparkour.language")
    @PlayerOnly
    public void resetLanguage(Sender sender) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        languageChoices.reset(player.getUniqueId());
        messages.send(player, Keys.LANGUAGE_RESET);
    }

    @FromConfig(
            value = "lang-set-player",
            fallbackName = "lang set-player",
            description = "Set the language another player reads")
    @Permission("uxmparkour.admin.language")
    public void setLanguageOf(
            Sender sender,
            @Arg("player") @SuggestUsing(PlayerNames.KEY) String name,
            @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        anotherPlayer().set(sender.bukkit(), name, language);
    }

    @FromConfig(
            value = "lang-reset-player",
            fallbackName = "lang reset-player",
            description = "Clear the language another player chose")
    @Permission("uxmparkour.admin.language")
    public void resetLanguageOf(Sender sender, @Arg("player") @SuggestUsing(PlayerNames.KEY) String name) {
        anotherPlayer().reset(sender.bukkit(), name);
    }

    private LanguageOfAnotherPlayer anotherPlayer() {
        return new LanguageOfAnotherPlayer(
                messages, languageChoices, () -> languageSettings.get().forcedLocale());
    }

    private Component availableLanguages(Player player) {
        Component separator = messages.render(player, Keys.LANGUAGE_SEPARATOR);
        return Component.join(
                JoinConfiguration.separator(separator),
                languageChoices.available().stream()
                        .map(locale -> Component.text(LanguageNames.of(locale)))
                        .toList());
    }

    private boolean refusedBecauseForced(Player player) {
        Optional<Locale> forced = languageSettings.get().forcedLocale();
        if (forced.isEmpty()) {
            return false;
        }
        messages.send(player, Keys.LANGUAGE_FORCED, Text.placeholder("language", LanguageNames.of(forced.get())));
        return true;
    }

    private Player languagePlayer(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }
}
