package com.uxplima.parkour.bootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import com.uxplima.parkour.adapter.ValueNames;
import com.uxplima.parkour.adapter.inbound.command.AdminCommand;
import com.uxplima.parkour.adapter.inbound.command.LanguageSuggestions;
import com.uxplima.parkour.adapter.inbound.command.NameSuggestions;
import com.uxplima.parkour.adapter.inbound.command.ParkourCommand;
import com.uxplima.parkour.adapter.inbound.command.SuggestionKeys;
import com.uxplima.parkour.adapter.inbound.gui.ArenaEditorMenu;
import com.uxplima.parkour.adapter.inbound.gui.ArenaListMenu;
import com.uxplima.parkour.adapter.inbound.gui.ArenaMenus;
import com.uxplima.parkour.adapter.inbound.gui.ThemeMenu;
import com.uxplima.parkour.adapter.inbound.gui.Windows;
import com.uxplima.parkour.adapter.inbound.listener.LanguageListener;
import com.uxplima.parkour.adapter.inbound.listener.MarkListener;
import com.uxplima.parkour.adapter.inbound.listener.RunListener;
import com.uxplima.parkour.adapter.inbound.listener.RunMoments;
import com.uxplima.parkour.adapter.outbound.BukkitCourseBlocks;
import com.uxplima.parkour.adapter.outbound.BukkitInventoryVault;
import com.uxplima.parkour.adapter.outbound.BukkitPlayerTransfer;
import com.uxplima.parkour.adapter.outbound.BukkitRunEffects;
import com.uxplima.parkour.adapter.outbound.HoconArenaRepository;
import com.uxplima.parkour.adapter.outbound.Materials;
import com.uxplima.parkour.adapter.outbound.ParkourBoardText;
import com.uxplima.parkour.adapter.outbound.ParkourPlaceholders;
import com.uxplima.parkour.adapter.outbound.PluginHealth;
import com.uxplima.parkour.adapter.outbound.PluginSettings;
import com.uxplima.parkour.adapter.outbound.RegionWork;
import com.uxplima.parkour.adapter.outbound.SqlProfileRepository;
import com.uxplima.parkour.adapter.outbound.WalletRewards;
import com.uxplima.parkour.adapter.outbound.economy.ParkourWallet;
import com.uxplima.parkour.adapter.outbound.economy.ServerCurrencies;
import com.uxplima.parkour.application.AdvanceRun;
import com.uxplima.parkour.application.ArenaMarks;
import com.uxplima.parkour.application.ChoosePreference;
import com.uxplima.parkour.application.EditArena;
import com.uxplima.parkour.application.EndRun;
import com.uxplima.parkour.application.ErasePlayer;
import com.uxplima.parkour.application.ParkourSessions;
import com.uxplima.parkour.application.RestartRun;
import com.uxplima.parkour.application.RunBoards;
import com.uxplima.parkour.application.StartRun;
import com.uxplima.parkour.application.message.Keys;
import com.uxplima.parkour.application.port.ArenaRepository;
import com.uxplima.parkour.application.port.CourseBlocks;
import com.uxplima.parkour.application.port.InventoryVault;
import com.uxplima.parkour.application.port.PlayerTransfer;
import com.uxplima.parkour.application.port.ProfileRepository;
import com.uxplima.parkour.application.port.Rewards;
import com.uxplima.parkour.application.port.RunEffects;
import com.uxplima.parkour.domain.Difficulty;
import com.uxplima.parkour.domain.Milestone;
import com.uxplima.parkour.domain.MoneyGrant;
import com.uxplima.parkour.domain.Theme;
import com.uxplima.uxmlib.bedrock.BedrockDetector;
import com.uxplima.uxmlib.bedrock.BedrockScreen;
import com.uxplima.uxmlib.board.BoardAnswers;
import com.uxplima.uxmlib.board.BoardPresence;
import com.uxplima.uxmlib.board.BoardRecorder;
import com.uxplima.uxmlib.board.BoardStore;
import com.uxplima.uxmlib.board.SqlBoardStore;
import com.uxplima.uxmlib.board.Standings;
import com.uxplima.uxmlib.command.annotation.AnnotatedCommands;
import com.uxplima.uxmlib.command.annotation.CommandMessages;
import com.uxplima.uxmlib.command.annotation.ConfiguredCommands;
import com.uxplima.uxmlib.command.annotation.ParamResolvers;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.config.ClasspathFiles;
import com.uxplima.uxmlib.content.ContentHooks;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.gui.CatalogueWords;
import com.uxplima.uxmlib.gui.Guis;
import com.uxplima.uxmlib.gui.input.PlayerInput;
import com.uxplima.uxmlib.gui.style.MenuSoundsFile;
import com.uxplima.uxmlib.menu.MenuBasics;
import com.uxplima.uxmlib.menu.Menus;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.binding.MenuPlaceholders;
import com.uxplima.uxmlib.menu.render.ItemRenderer;
import com.uxplima.uxmlib.menu.render.MenuRenderer;
import com.uxplima.uxmlib.menu.runtime.MenuListener;
import com.uxplima.uxmlib.scheduler.PaperScheduler;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StorageCopy;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.language.FilePlayerLanguages;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageFileUpdates;
import com.uxplima.uxmlib.text.language.LanguageResolver;
import com.uxplima.uxmlib.text.language.LanguageServices;
import com.uxplima.uxmlib.text.language.Languages;
import com.uxplima.uxmlib.text.message.LocaleSource;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.ThemeFiles;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurateException;

final class PluginModule {

    private static final String THEME_FOLDER = "uxmTheme";

    private static final String MESSAGES = "messages";

    private static final String MIGRATIONS = "db/migration";

    private static final String MENUS = "menus";

    private record Window(String id, int rows) {}

    private static final List<Window> WINDOWS = List.of(
            new Window(ThemeMenu.MENU, 3), new Window(ArenaListMenu.MENU, 6), new Window(ArenaEditorMenu.MENU, 5));

    private final JavaPlugin plugin;
    private final PluginSettings settings;

    private @Nullable Database database;
    private com.uxplima.uxmlib.storage.sql.@org.jspecify.annotations.Nullable StorageSettings storageOpened;

    private @Nullable DataSynchronizer sync;

    private @Nullable Runnable unpublish;

    private @Nullable Styler styler;
    private @Nullable PlayerInput playerInput;

    private @Nullable Messages messages;

    private @Nullable FilePlayerLanguages store;

    private @Nullable LanguageResolver resolver;

    private @Nullable Languages languages;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle saveTask;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle boardTask;

    private static final java.time.Duration SAVE_PERIOD = java.time.Duration.ofMinutes(5L);

    private @Nullable Menus menus;
    private @Nullable MenuListener menuClicks;
    private @Nullable Windows windows;
    private @Nullable RegionWork work;
    private @Nullable EndRun endRun;

    PluginModule(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Path dataFolder = plugin.getDataFolder().toPath();
        extractDefaults(dataFolder);
        this.settings = new PluginSettings(dataFolder.resolve("config.conf"));
    }

    void wire() {
        Operands.readingSkills(ContentHooks.skillLevels(plugin.getServer()));
        Path dataFolder = plugin.getDataFolder().toPath();
        Scheduler scheduler = new PaperScheduler(plugin);
        RegionWork regionWork = new RegionWork(scheduler);
        this.work = regionWork;
        this.languages = readLanguages();
        reportLanguageProblems();

        FilePlayerLanguages chosen =
                FilePlayerLanguages.loadedFrom(plugin.getDataFolder().toPath().resolve("languages.conf"));
        this.store = chosen;

        LanguageResolver languageResolver =
                new LanguageResolver(() -> settings.current().language(), chosen, LanguageServices::registered);
        this.resolver = languageResolver;
        LanguageChoices languageChoices = new LanguageChoices(
                this::foundLocales, languageResolver, settings.current().language());

        Messages messages = buildMessages(languageResolver);
        this.messages = messages;
        settings.afterReload(this::reloadMessages);
        Materials materials = new Materials();
        Guis.install(plugin, scheduler);

        Database openDatabase = openDatabase(dataFolder);
        this.database = openDatabase;
        DataSynchronizer sync = DataSynchronizers.forStore(
                settings.current().storage(),
                openDatabase,
                scheduler,
                settings.current().syncEvery());
        this.sync = sync;

        SqlProfileRepository profileRepository = new SqlProfileRepository(
                openDatabase, settings.current().storage().table("profile"), scheduler, plugin.getSLF4JLogger(), sync);
        ProfileRepository profiles = profileRepository;
        java.time.Clock clock = java.time.Clock.systemUTC();
        SqlBoardStore boardRepository = new SqlBoardStore(
                openDatabase,
                settings.current().storage().table("board"),
                settings.current().storage().table("name"),
                plugin.getLogger());
        com.uxplima.uxmlib.board.Leaderboard board = new com.uxplima.uxmlib.board.Leaderboard(
                boardRepository,
                java.util.Arrays.stream(com.uxplima.parkour.domain.BoardKind.values())
                        .map(com.uxplima.parkour.domain.BoardKind::board)
                        .toList(),
                this::nameOf,
                () -> settings.current().leaderboard(),
                clock);
        Standings standings = new Standings(boardRepository, board);
        BoardRecorder recorder = new BoardRecorder(boardRepository, board, standings, scheduler::async, clock);
        BoardPresence presence = new BoardPresence(standings, boardRepository);
        HoconArenaRepository arenaRepository =
                new HoconArenaRepository(dataFolder.resolve("arenas.conf"), plugin.getSLF4JLogger());
        ArenaRepository arenas = arenaRepository;

        CourseBlocks blocks =
                new BukkitCourseBlocks(plugin.getServer(), regionWork, materials, plugin.getSLF4JLogger());
        PlayerTransfer transfer = new BukkitPlayerTransfer(plugin.getServer(), regionWork, plugin.getSLF4JLogger());
        InventoryVault vault = new BukkitInventoryVault(plugin.getServer(), messages, materials);
        RunEffects effects = new BukkitRunEffects(plugin.getServer(), regionWork, settings, plugin.getSLF4JLogger());
        ParkourWallet wallet = buildWallet();
        Rewards rewards = new WalletRewards(plugin.getServer(), wallet, plugin.getSLF4JLogger());
        reportUnpayableMilestones(wallet);

        ParkourSessions sessions = new ParkourSessions();
        EndRun end = new EndRun(sessions, profiles, vault, transfer, blocks, effects, new RunBoards(recorder::add));
        this.endRun = end;
        StartRun start = new StartRun(
                arenas,
                profiles,
                settings,
                sessions,
                vault,
                transfer,
                blocks,
                effects,
                () -> ThreadLocalRandom.current().nextLong(),
                System::currentTimeMillis);
        AdvanceRun advance = new AdvanceRun(sessions, blocks, effects, rewards, end);
        RestartRun restart = new RestartRun(sessions, end, start);
        ChoosePreference preferences = new ChoosePreference(profiles, settings);
        EditArena editArena = new EditArena(arenas, settings);

        MenuBindings bindings = new MenuBindings();
        MenuRenderer renderer = new MenuRenderer(
                new ItemRenderer(
                        new CatalogueWords(messages, styler()), () -> styler().theme(), bindings.placeholders()),
                bindings.conditions());
        Menus engine = Menus.builder(renderer, scheduler, bindings.lists())
                .openRegistries(bindings.actions(), bindings.conditions())
                // pair every open falls through to a chest and a Bedrock player is left with a
                .bedrock(BedrockDetector.forServer(plugin.getServer()), BedrockScreen.forServer(plugin.getServer()))
                .build();
        this.menus = engine;
        MenuBasics.register(bindings, engine);
        MenuPlaceholders.registerPaging(bindings.placeholders());
        MenuSoundsFile menuSounds =
                MenuSoundsFile.read(plugin.getDataFolder().toPath().resolve("config.conf"), "menu.sounds");
        settings.afterReload(menuSounds::reload);
        MenuListener clicks = MenuListener.builder(
                        renderer, bindings.actions(), bindings.conditions(), scheduler, plugin)
                .feedback(menuSounds)
                .build();
        clicks.install();
        this.menuClicks = clicks;
        Windows openWindows = new Windows(engine, messages, dataFolder, Log.of(plugin.getLogger()));
        this.windows = openWindows;

        ThemeMenu menu = new ThemeMenu(bindings, openWindows, settings, profiles, preferences, messages, styler());

        ArenaMarks marks = new ArenaMarks();
        this.playerInput = new PlayerInput(plugin);
        playerInput.install();
        ArenaListMenu arenaList =
                new ArenaListMenu(bindings, openWindows, arenas, editArena, end, playerInput, messages, styler());
        ArenaEditorMenu arenaEditor =
                new ArenaEditorMenu(bindings, openWindows, settings, editArena, marks, arenaList, messages, styler());
        arenaList.editorOpensWith(arenaEditor::open);
        readWindows();
        for (String unanswered : bindings.validate(openWindows.specs())) {
            plugin.getSLF4JLogger().warn("A window file names '{}', and nothing answers it.", unanswered);
        }
        ArenaMenus menus = new ArenaMenus() {
            @Override
            public void openList(Player player) {
                arenaList.open(player);
            }

            @Override
            public void openEditor(Player player, String arenaId) {
                arenaEditor.open(player, arenaId);
            }
        };

        plugin.getServer().getPluginManager().registerEvents(profileRepository, plugin);
        plugin.getServer().getPluginManager().registerEvents(presence, plugin);
        profileRepository.loadOnline(plugin.getServer().getOnlinePlayers().stream()
                .collect(java.util.stream.Collectors.toMap(Player::getUniqueId, Player::getName)));
        presence.loadOnline(plugin.getServer().getOnlinePlayers(), scheduler::async);
        plugin.getServer()
                .getPluginManager()
                .registerEvents(new MarkListener(marks, editArena, arenaEditor, messages), plugin);
        plugin.getServer()
                .getPluginManager()
                .registerEvents(
                        new RunListener(
                                sessions,
                                advance,
                                end,
                                restart,
                                settings,
                                messages,
                                new RunMoments(plugin.getServer(), scheduler, messages, wallet, styler())),
                        plugin);

        registerCommands(
                dataFolder,
                scheduler,
                arenaRepository,
                messages,
                start,
                end,
                restart,
                preferences,
                profiles,
                board,
                boardRepository,
                standings,
                menu,
                editArena,
                arenas,
                menus,
                languageChoices);
        plugin.getServer().getPluginManager().registerEvents(new LanguageListener(languageResolver), plugin);
        this.saveTask = scheduler.asyncTimer(SAVE_PERIOD, SAVE_PERIOD, handle -> saveChoices());
        java.time.Duration every = settings.current().leaderboard().refresh();
        this.boardTask = scheduler.asyncTimer(java.time.Duration.ZERO, every, handle -> board.refresh());
        registerPlaceholders(
                sessions,
                profiles,
                new BoardAnswers(
                        board,
                        standings,
                        new ParkourBoardText((key, reader, values) -> wordFor(
                                key, reader == null ? null : plugin.getServer().getOfflinePlayer(reader), values)),
                        () -> settings.current().leaderboard().emptyHead()));
    }

    private java.util.List<com.uxplima.uxmlib.health.HealthCheck> healthChecks() {
        Database opened = this.database;
        com.uxplima.uxmlib.storage.sql.StorageSettings openedWith = this.storageOpened;
        Windows open = this.windows;
        return java.util.List.of(
                PluginHealth.storage(
                        () -> opened != null && opened.ping(),
                        () -> opened == null || openedWith == null ? "not open" : openedWith.describe(opened)),
                PluginHealth.windows(() -> open == null ? 0 : open.specs().size()),
                PluginHealth.placeholders(() -> unpublish != null));
    }

    private void takeThePlaceholdersDown() {
        if (unpublish != null) {
            unpublish.run();
            unpublish = null;
        }
    }

    void shutdown() {
        Operands.forgetEverything();
        takeThePlaceholdersDown();
        if (boardTask != null) {
            boardTask.cancel();
            boardTask = null;
        }
        if (saveTask != null) {
            saveTask.cancel();
            saveTask = null;
        }
        saveChoices();
        if (menuClicks != null) {
            menuClicks.uninstall();
            menuClicks = null;
        }
        if (menus != null) {
            menus.shutdown();
            menus = null;
        }
        if (work != null) {
            work.stopping();
        }
        if (endRun != null) {
            endRun.endEverything(EndRun.Reason.SHUTDOWN);
        }
        Guis.uninstall();
        if (sync != null) {
            sync.close();
            sync = null;
        }
        if (database != null) {
            database.close();
        }
    }

    private void registerPlaceholders(ParkourSessions sessions, ProfileRepository profiles, BoardAnswers boards) {
        if (plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI") == null) {
            return;
        }
        this.unpublish = new ParkourPlaceholders(sessions, profiles, boards)
                .register(plugin.getPluginMeta().getVersion())
                .orElse(null);
    }

    private String nameOf(java.util.UUID player) {
        String name = plugin.getServer().getOfflinePlayer(player).getName();
        return name == null ? player.toString() : name;
    }

    private String wordFor(Keys key, @Nullable OfflinePlayer viewer, java.util.Map<String, String> values) {
        Messages current = messages;
        if (current == null) {
            return "";
        }
        Player online = viewer == null ? null : viewer.getPlayer();
        Audience reader = online == null ? Audience.empty() : online;
        net.kyori.adventure.text.minimessage.tag.resolver.TagResolver[] filled = values.entrySet().stream()
                .map(entry -> Text.placeholder(entry.getKey(), entry.getValue()))
                .toArray(net.kyori.adventure.text.minimessage.tag.resolver.TagResolver[]::new);
        return PlainTextComponentSerializer.plainText().serialize(current.render(reader, key, filled));
    }

    private void registerCommands(
            Path dataFolder,
            Scheduler scheduler,
            HoconArenaRepository arenaRepository,
            Messages messages,
            StartRun start,
            EndRun end,
            RestartRun restart,
            ChoosePreference preferences,
            ProfileRepository profiles,
            com.uxplima.uxmlib.board.Leaderboard leaderboard,
            BoardStore boardRepository,
            Standings standings,
            ThemeMenu menu,
            EditArena editArena,
            ArenaRepository arenas,
            ArenaMenus menus,
            LanguageChoices languageChoices) {
        ConfiguredCommands commands = ConfiguredCommands.load(dataFolder.resolve("commands.conf"));
        ParamResolvers resolvers = ParamResolvers.withDefaults()
                .messages(CommandMessages.fromCatalogue(messages))
                .locales(Objects.requireNonNull(resolver, "resolver"))
                .replacer(FromConfig.class, commands.replacer())
                .suggestions(LanguageSuggestions.KEY, new LanguageSuggestions(languageChoices))
                .suggestions(SuggestionKeys.ARENA, new NameSuggestions(arenaRepository::names))
                .suggestions(
                        SuggestionKeys.THEME,
                        new NameSuggestions(
                                () -> settings.themes().stream().map(Theme::id).toList()))
                .suggestions(
                        SuggestionKeys.DIFFICULTY,
                        new NameSuggestions(() -> settings.difficulties().stream()
                                .map(Difficulty::id)
                                .toList()))
                .suggestions(
                        SuggestionKeys.PIECE,
                        new NameSuggestions(() ->
                                List.of("start", "heading", "corner1", "corner2", "difficulty", "theme", "world")))
                .suggestions(
                        SuggestionKeys.BOARD,
                        new NameSuggestions(() -> java.util.Arrays.stream(com.uxplima.parkour.domain.BoardKind.values())
                                .map(com.uxplima.parkour.domain.BoardKind::word)
                                .toList()))
                .suggestions(
                        SuggestionKeys.PERIOD,
                        new NameSuggestions(() -> settings.current().leaderboard().periods().stream()
                                .sorted()
                                .map(com.uxplima.uxmlib.board.BoardPeriod::word)
                                .toList()))
                .suggestions(
                        SuggestionKeys.WORLD,
                        new NameSuggestions(() -> plugin.getServer().getWorlds().stream()
                                .map(org.bukkit.World::getName)
                                .toList()));

        if (commands.isEnabled(ParkourCommand.KEY, "parkour")) {
            AnnotatedCommands.register(
                    plugin,
                    new ParkourCommand(
                            start,
                            end,
                            restart,
                            preferences,
                            profiles,
                            leaderboard,
                            menu,
                            messages,
                            languageChoices,
                            () -> settings.current().language()),
                    resolvers,
                    scheduler);
        }
        if (commands.isEnabled(AdminCommand.KEY, "uxmparkour")) {
            AnnotatedCommands.register(
                    plugin,
                    new AdminCommand(
                            settings,
                            editArena,
                            arenas,
                            end,
                            menus,
                            messages,
                            plugin.getPluginMeta().getVersion(),
                            scheduler,
                            this::healthChecks,
                            new ErasePlayer(profiles, boardRepository, standings, leaderboard)),
                    resolvers,
                    scheduler);
        }
    }

    private Database openDatabase(Path dataFolder) {
        StorageSettings storage = settings.current().storage();
        Database opened = storage.open(dataFolder, plugin.getName());
        this.storageOpened = storage;
        Consumer<Database> migrate = into ->
                storage.migrate(into, SchemaMigrations.load(getClass().getClassLoader(), MIGRATIONS), "profile");
        StorageCopy.atStart(storage, dataFolder, migrate, opened);
        return opened;
    }

    private Styler styler() {
        if (styler == null) {
            styler = new Styler(loadTheme());
        }
        return styler;
    }

    private com.uxplima.uxmlib.text.style.Theme loadTheme() {
        Path dataFolder = plugin.getDataFolder().toPath();
        try {
            return ThemeFiles.load(ThemeFiles.shared(dataFolder, THEME_FOLDER), ThemeFiles.own(dataFolder));
        } catch (ConfigurateException | IllegalArgumentException unreadableTheme) {
            plugin.getSLF4JLogger().warn("Cannot read theme.conf. The shipped palette is used.", unreadableTheme);
            return com.uxplima.uxmlib.text.style.Theme.defaults();
        }
    }

    private Messages buildMessages(LocaleSource locales) {
        return new Messages(loadCatalog(), locales);
    }

    private Locale defaultLocale() {
        return settings.current().language().defaultLocale();
    }

    private ParkourWallet buildWallet() {
        return new ParkourWallet(ServerCurrencies.of(
                plugin.getName(), settings.current().economy().treasuryWait(), System.getLogger(plugin.getName())));
    }

    private void reportUnpayableMilestones(ParkourWallet wallet) {
        for (Milestone milestone :
                settings.current().runRules().milestones().byJumps().values()) {
            for (MoneyGrant grant : milestone.money()) {
                wallet.problemWith(grant.backend())
                        .ifPresent(problem -> plugin.getSLF4JLogger()
                                .warn("The milestone at {} jumps {}", milestone.jumps(), problem));
            }
        }
    }

    private void reloadMessages() {
        if (messages == null) {
            return;
        }
        styler().reload(loadTheme());
        this.languages = readLanguages();
        reportLanguageProblems();
        LanguageResolver current = resolver;
        messages.reload(
                loadCatalog(),
                current == null ? LocaleSource.ofDefault(defaultLocale()) : current,
                Map.of(),
                TagResolver.empty());
        readWindows();
    }

    private void readWindows() {
        Windows open = windows;
        if (open == null) {
            return;
        }
        for (Window window : WINDOWS) {
            open.read(window.id(), window.rows());
        }
    }

    private Languages readLanguages() {
        return Languages.load(
                plugin.getDataFolder().toPath().resolve(MESSAGES),
                defaultLocale(),
                getClass().getClassLoader(),
                MESSAGES);
    }

    private void reportLanguageProblems() {
        Languages read = languages;
        if (read == null) {
            return;
        }
        for (String problem : read.problems()) {
            plugin.getSLF4JLogger().warn(problem);
        }
    }

    private MessageCatalog loadCatalog() {
        Languages read = languages;
        if (read == null) {
            read = readLanguages();
            this.languages = read;
        }
        return styler().style(
                        read.catalog(), List.of(Keys.values()), read.entries(), defaultLocale(), ValueNames::supplied);
    }

    private java.util.Set<Locale> foundLocales() {
        Languages read = languages;
        return read == null ? java.util.Set.of(defaultLocale()) : read.locales();
    }

    private void saveChoices() {
        FilePlayerLanguages open = store;
        if (open == null || !open.dirty()) {
            return;
        }
        try {
            open.save();
        } catch (RuntimeException unwritable) {
            plugin.getSLF4JLogger().warn("Cannot write the language store.", unwritable);
        }
    }

    private void mergeShippedConfig(Path dataFolder) {
        Path file = dataFolder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                plugin.getSLF4JLogger()
                        .info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                                + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            plugin.getSLF4JLogger().warn("config.conf could not be brought up to date: {}", unreadable.getMessage());
        }
    }

    private void extractDefaults(Path dataFolder) {
        saveIfAbsent(dataFolder, "config.conf");
        mergeShippedConfig(dataFolder);
        saveIfAbsent(dataFolder, "commands.conf");
        saveSharedTheme(dataFolder);
        saveIfAbsent(dataFolder, "arenas.conf");
        for (String window : ClasspathFiles.list(getClass().getClassLoader(), MENUS)) {
            saveIfAbsent(dataFolder, MENUS + "/" + window);
        }
        reportCorrectedLines(
                LanguageFileUpdates.bringUpToDate(getClass().getClassLoader(), MESSAGES, dataFolder.resolve(MESSAGES)));
    }

    private void saveSharedTheme(Path dataFolder) {
        Path shared = ThemeFiles.shared(dataFolder, THEME_FOLDER);
        if (Files.isRegularFile(shared)) {
            return;
        }
        try (InputStream shipped = plugin.getResource("theme.conf")) {
            if (shipped == null) {
                return;
            }
            Path folder = shared.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.copy(shipped, shared);
        } catch (IOException unwritable) {
            plugin.getSLF4JLogger()
                    .warn("Cannot write the theme to {}. The shipped palette is used.", shared, unwritable);
        }
    }

    private void saveIfAbsent(Path dataFolder, String resource) {
        if (Files.isRegularFile(dataFolder.resolve(resource))) {
            return;
        }
        plugin.saveResource(resource, false);
    }

    private void reportCorrectedLines(LanguageFileUpdates.Report report) {
        if (!report.updated().isEmpty()) {
            plugin.getSLF4JLogger()
                    .info(
                            "Corrected {} language lines nobody had changed: {}",
                            report.updated().size(),
                            report.updated());
        }
    }
}
