package com.uxplima.parkour.application.message;

import com.uxplima.parkour.domain.ArenaDefinition;
import com.uxplima.uxmlib.text.message.MessageKey;

public enum Keys implements MessageKey {
    LANGUAGE_CURRENT("language.current", "<tag:'PARKOUR'> <body>You read this in <value><language><body>."),
    LANGUAGE_CHOICES("language.choices", "<tag:'PARKOUR'> <body>You may read it in <value><languages><body>."),
    LANGUAGE_CHANGED("language.changed", "<tag:'PARKOUR'> <body>You now read this in <value><language><body>."),
    LANGUAGE_ALREADY("language.already", "<tag:'PARKOUR'> <body>You already read this in <value><language><body>."),
    LANGUAGE_RESET("language.reset", "<tag:'PARKOUR'> <body>You no longer have a language of your own."),
    LANGUAGE_SEPARATOR("language.separator", "<dim>, "),
    LANGUAGE_UNKNOWN(
            "language.unknown",
            "<etag:'ERROR'> <body>This server has no <value><input><body>. It has <value><languages><body>."),
    LANGUAGE_FORCED(
            "language.forced",
            "<etag:'ERROR'> <body>This server reads one language, and it is <value><language><body>."),
    LANGUAGE_SET_PLAYER(
            "language.set-player", "<tag:'PARKOUR'> <value><player><body> now reads <value><language><body>."),
    LANGUAGE_SET_PLAYER_AWAY(
            "language.set-player-away",
            "<tag:'PARKOUR'> <value><player><body> is away and reads <value><language><body> from their next join."),
    LANGUAGE_RESET_PLAYER(
            "language.reset-player", "<tag:'PARKOUR'> <value><player><body> no longer has a language of their own."),
    LANGUAGE_RESET_PLAYER_AWAY(
            "language.reset-player-away",
            "<tag:'PARKOUR'> <value><player><body> is away, and their language is cleared at their next join."),
    LANGUAGE_FORCED_ANYWAY(
            "language.forced-anyway",
            "<tag:'PARKOUR'> <body>It is kept, and everyone reads <value><language><body> while that is forced."),
    LANGUAGE_UNKNOWN_PLAYER(
            "language.unknown-player", "<etag:'ERROR'> <body>Nobody called <value><input><body> has played here."),

    VERSION("admin.version", "<tag:'PARKOUR'> <body>uxmParkour <value><version>"),
    RELOADED("admin.reloaded", "<tag:'PARKOUR'> <body>The configuration is loaded again, in <value><ms><body> ms."),
    RELOAD_FAILED("admin.reload-failed", "<etag:'ERROR'> <body>The reload failed. The console holds the reason."),

    JOINED("run.joined", "<tag:'PARKOUR'> <body>You are in <value><arena><body>. Good luck."),
    ALREADY_RUNNING("run.already-running", "<etag:'ERROR'> <body>You are already running in <value><arena><body>."),
    NO_SUCH_ARENA("run.no-such-arena", "<etag:'ERROR'> <body>There is no arena called <value><arena><body>."),
    NO_ARENAS("run.no-arenas", "<etag:'ERROR'> <body>No arena has been built yet."),
    LEFT("run.left", "<tag:'PARKOUR'> <body>You left after <value><jumps><body> jumps."),
    NOT_RUNNING("run.not-running", "<etag:'ERROR'> <body>You are not in a run."),
    FELL("run.fell", "<tag:'PARKOUR'> <body>You fell after <value><jumps><body> jumps."),
    RESTARTED("run.restarted", "<tag:'PARKOUR'> <body>Starting again. Your last run was <value><jumps><body> jumps."),
    EXHAUSTED(
            "run.exhausted",
            "<tag:'PARKOUR'> <warn>The arena has no room left. Your run ended at <value><jumps><body>."),
    PERSONAL_BEST("run.personal-best", "<tag:'PARKOUR'> <body>A new personal best: <cta><jumps><body> jumps."),
    RUN_SUMMARY("run.summary", "<subtext>Best <value><best><subtext>, this run <value><jumps>"),

    MILESTONE_REACHED(
            "milestone.reached",
            "<tag:'PARKOUR'> <body><value><jumps><body> jumps. Reward: <money><caps><reward></caps><body>."),
    MILESTONE_NO_ECONOMY(
            "milestone.no-economy",
            "<tag:'PARKOUR'> <body><value><jumps><body> jumps. No economy is installed, so nothing was paid."),
    MILESTONE_BROADCAST(
            "milestone.broadcast",
            "<tag:'PARKOUR'> <body><value><player><body> reached <value><jumps><body> jumps in the parkour."),

    STATS_HEADER("stats.header", "<tag:'PARKOUR'> <body>The parkour record of <value><player>"),
    STATS_BEST("stats.best", "<subtext>Best run <value><best>"),
    STATS_TOTAL_JUMPS("stats.total-jumps", "<subtext>Total jumps <value><jumps>"),
    STATS_TOTAL_RUNS("stats.total-runs", "<subtext>Total runs <value><runs>"),
    STATS_RESET("stats.reset", "<tag:'PARKOUR'> <body><value><player><body> is off the record and every board."),
    STATS_UNKNOWN("stats.unknown", "<etag:'ERROR'> <body>Nobody called <value><player><body> has run."),

    TOP_HEADER("top.header", "<tag:'PARKOUR'> <body><board><subtext>, <period>"),
    TOP_LINE("top.line", "<crumb><rank><subtext> <value><player><subtext> with <value><score>"),
    TOP_EMPTY("top.empty", "<tag:'PARKOUR'> <body>Nobody is on this board yet."),
    TOP_UNKNOWN("top.unknown", "<etag:'ERROR'> <body>There is no board <value><board> <period><body>."),
    BOARD_BEST("board.best", "The longest runs"),
    BOARD_JUMPS("board.jumps", "The most jumps"),
    BOARD_RUNS("board.runs", "The most runs"),
    PERIOD_ALLTIME("period.alltime", "all time"),
    PERIOD_MONTHLY("period.monthly", "this month"),
    PERIOD_WEEKLY("period.weekly", "this week"),
    PERIOD_DAILY("period.daily", "today"),

    PLACEHOLDER_NOBODY("placeholder.nobody", "Nobody"),
    PLACEHOLDER_NONE("placeholder.none", "-"),
    PLACEHOLDER_RESETS_DAYS("placeholder.resets.days", "<days>d <hours>h"),
    PLACEHOLDER_RESETS_HOURS("placeholder.resets.hours", "<hours>h <minutes>m"),
    PLACEHOLDER_RESETS_MINUTES("placeholder.resets.minutes", "<minutes>m"),

    THEME_CHOSEN("theme.chosen", "<tag:'PARKOUR'> <body>Your blocks are now <value><theme><body>."),
    THEME_UNKNOWN("theme.unknown", "<etag:'ERROR'> <body>There is no palette called <value><theme><body>."),

    DIFFICULTY_CHOSEN("difficulty.chosen", "<tag:'PARKOUR'> <body>Your difficulty is now <value><difficulty><body>."),
    DIFFICULTY_UNKNOWN(
            "difficulty.unknown", "<etag:'ERROR'> <body>There is no difficulty called <value><difficulty><body>."),

    PREFERENCES_CLEARED("preferences.cleared", "<tag:'PARKOUR'> <body>You now follow whatever the arena sets."),

    MENU_MISSING("menu.missing", "<etag:'ERROR'> <body>There is no window file called <value><menu><body>."),
    MENU_TITLE("menu.title", "Parkour palettes"),
    MENU_LORE_DESCRIPTION("menu.lore.description", "Description"),
    MENU_LORE_DETAILS("menu.lore.details", "Details"),
    MENU_BUTTON_PREVIOUS("menu.button.previous", "<accent>← Previous page"),
    MENU_BUTTON_NEXT("menu.button.next", "<accent>→ Next page"),
    MENU_THEME_CRUMB("menu.theme.crumb", "Palette"),
    MENU_THEME_DESCRIPTION(
            "menu.theme.description", "The blocks your course is built from.\nIt changes nothing about the jumps."),
    MENU_THEME_STATE_LABEL("menu.theme.state-label", "State"),
    MENU_THEME_STATE_ACTIVE("menu.theme.state-active", "<good>In use"),
    MENU_THEME_STATE_FREE("menu.theme.state-free", "<value>Ready"),
    MENU_THEME_ACTION_SELECT("menu.theme.action-select", "<cta>Click<subtext> to build with it"),
    MENU_THEME_ACTION_ACTIVE("menu.theme.action-active", "<subtext>You are building with this one"),

    ITEM_RESTART_NAME("item.restart.name", "<good>Start again"),
    ITEM_RESTART_LORE("item.restart.lore", "<cta>Right click<subtext> to reset your run"),
    ITEM_LEAVE_NAME("item.leave.name", "<bad>Leave"),
    ITEM_LEAVE_LORE("item.leave.lore", "<cta>Right click<subtext> to end your run"),

    ARENA_CREATED(
            "arena.created",
            "<tag:'PARKOUR'> <body><value><arena><body> is created, empty and shut. Set its pieces, then run"
                    + " <value>enable <arena><body>."),
    ARENA_EDIT_UPDATED(
            "arena.edit-updated",
            "<tag:'PARKOUR'> <body><value><arena><body> is saved. Still to set: <value><missing>"),
    ARENA_READY(
            "arena.ready",
            "<tag:'PARKOUR'> <body><value><arena><body> has every piece. Run <value>enable <arena><body> to open"
                    + " it."),
    ARENA_EXISTS(
            "arena.exists",
            "<etag:'ERROR'> <body><value><arena><body> already exists. Edit it, or choose another name."),
    ARENA_TELEPORTED("arena.teleported", "<tag:'PARKOUR'> <body>You are at the start of <value><arena><body>."),
    ARENA_WORLD_MISSING("arena.world-missing", "<etag:'ERROR'> <body>The world <value><world><body> is not loaded."),
    ARENA_WORLD_NEEDED(
            "arena.world-needed",
            "<etag:'ERROR'> <body>The console stands nowhere. Name the world: <value>create <name> <world>"),
    ARENA_HERE_NEEDS_A_PLAYER(
            "arena.here-needs-a-player",
            "<etag:'ERROR'> <body><value>here<body> reads where you stand, so only a player can use it. Give"
                    + " numbers instead."),
    ARENA_NO_SUCH_PIECE(
            "arena.no-such-piece",
            "<etag:'ERROR'> <body>An arena has no piece called <value><piece><body>. The pieces are:"
                    + " <value>start, heading, corner1, corner2, difficulty, theme, world<body>."),
    ARENA_NO_START("arena.no-start", "<etag:'ERROR'> <body><value><arena><body> has no start block yet."),
    ARENA_INCOMPLETE("arena.incomplete", "<etag:'ERROR'> <body>Still to set: <value><missing>"),
    ARENA_REJECTED("arena.rejected", "<etag:'ERROR'> <body>That is not something an arena can take: <value><reason>"),
    ARENA_SAVED("arena.saved", "<tag:'PARKOUR'> <body><value><arena><body> is saved."),
    ARENA_SHUT_INCOMPLETE(
            "arena.shut-incomplete",
            "<etag:'ERROR'> <body><value><arena><body> is saved, and it is shut now. Still to set:"
                    + " <value><missing>"),
    ARENA_SHUT_FAULT(
            "arena.shut-fault", "<etag:'ERROR'> <body><value><arena><body> is saved, and it is shut now: <reason>"),
    ARENA_OPENED("arena.opened", "<tag:'PARKOUR'> <body><value><arena><body> is open. A player can join it now."),
    ARENA_SHUT(
            "arena.shut",
            "<tag:'PARKOUR'> <body><value><arena><body> is shut. Nobody can join it while you work on it."),
    ARENA_DELETED("arena.deleted", "<tag:'PARKOUR'> <body><value><arena><body> is deleted."),
    ARENA_LIST_EMPTY("arena.list-empty", "<tag:'PARKOUR'> <body>No arena has been built yet."),
    ARENA_LIST("arena.list", "<tag:'PARKOUR'> <body>Arenas: <value><arenas>"),

    ARENA_SHOW_HEADER("arena.show.header", "<tag:'PARKOUR'> <body><value><arena>"),
    ARENA_SHOW_LINE("arena.show.line", "<subtext>  <piece> <body><value><setting>"),
    ARENA_SHOW_UNSET("arena.show.unset", "<subtext>  <piece> <warn>not set"),
    ARENA_FAULT_START_OUTSIDE_BOUNDARY(
            "arena.fault.start-outside-boundary",
            "<etag:'ERROR'> <body>The start block and the space above it must be inside the box."),

    ARENA_MARK_PROMPT(
            "arena.mark.prompt",
            "<tag:'PARKOUR'> <body>Click the block for <value><piece><body>. Type <value>cancel<body> to stop."),
    ARENA_MARK_DONE("arena.mark.done", "<tag:'PARKOUR'> <body><value><piece><body> is set."),
    ARENA_MARK_CANCELLED("arena.mark.cancelled", "<tag:'PARKOUR'> <body>Nothing was marked."),
    ARENA_NAME_PROMPT("arena.name.prompt", "<tag:'PARKOUR'> <body>Type a name for the new arena."),

    MENU_ADMIN_LIST_TITLE("menu.admin.list-title", "Arenas"),
    MENU_ADMIN_EDITOR_TITLE("menu.admin.editor-title", "Editing <arena>"),
    MENU_ADMIN_ARENA_CRUMB("menu.admin.arena-crumb", "Arena"),
    MENU_ADMIN_ARENA_DESCRIPTION(
            "menu.admin.arena-description",
            "One course, and every piece it is built from.\nOpen it to change a piece."),
    MENU_ADMIN_ARENA_ACTION(
            "menu.admin.arena-action", "<cta>Click<subtext> to edit it\n<cta>Shift right click<subtext> to delete it"),
    MENU_ADMIN_STATE_LABEL("menu.admin.state-label", "State"),
    MENU_ADMIN_STATE_OPEN("menu.admin.state-open", "<good>open"),
    MENU_ADMIN_STATE_SHUT("menu.admin.state-shut", "<warn>shut"),
    MENU_ADMIN_STATE_INCOMPLETE("menu.admin.state-incomplete", "<bad>still to set: <missing>"),
    MENU_ADMIN_CREATE_TITLE("menu.admin.create-title", "<good>New arena"),
    MENU_ADMIN_CREATE_DESCRIPTION(
            "menu.admin.create-description",
            "A new course in the world you stand in.\nYou are asked for a name first."),
    MENU_ADMIN_CREATE_ACTION("menu.admin.create-action", "<cta>Click<subtext> to name one"),
    MENU_ADMIN_PIECE_CRUMB("menu.admin.piece-crumb", "Piece"),
    MENU_ADMIN_PIECE_LABEL("menu.admin.piece-label", "Now"),
    MENU_ADMIN_PIECE_UNSET("menu.admin.piece-unset", "<warn>not set"),
    MENU_ADMIN_ACTION_HERE(
            "menu.admin.action-here",
            "<cta>Click<subtext> to take the block you stand on\n<cta>Right click<subtext> to click a block instead"),
    MENU_ADMIN_ACTION_LOOK("menu.admin.action-look", "<cta>Click<subtext> to take the way you are looking"),
    MENU_ADMIN_ACTION_NEXT("menu.admin.action-next", "<cta>Click<subtext> for the next one"),
    MENU_ADMIN_PIECE_START_TITLE("menu.admin.piece.start.title", "Start block"),
    MENU_ADMIN_PIECE_START_DESCRIPTION(
            "menu.admin.piece.start.description", "The block the first jump is made from.\nIt must be inside the box."),
    MENU_ADMIN_PIECE_HEADING_TITLE("menu.admin.piece.heading.title", "Heading"),
    MENU_ADMIN_PIECE_HEADING_DESCRIPTION(
            "menu.admin.piece.heading.description", "The way the course runs.\nEvery jump is built in this direction."),
    MENU_ADMIN_PIECE_CORNER1_TITLE("menu.admin.piece.corner1.title", "Corner one"),
    MENU_ADMIN_PIECE_CORNER1_DESCRIPTION(
            "menu.admin.piece.corner1.description",
            "One corner of the box the course may not leave.\nThe order of the two does not matter."),
    MENU_ADMIN_PIECE_CORNER2_TITLE("menu.admin.piece.corner2.title", "Corner two"),
    MENU_ADMIN_PIECE_CORNER2_DESCRIPTION("menu.admin.piece.corner2.description", "The opposite corner of the box."),
    MENU_ADMIN_PIECE_DIFFICULTY_TITLE("menu.admin.piece.difficulty.title", "Difficulty"),
    MENU_ADMIN_PIECE_DIFFICULTY_DESCRIPTION(
            "menu.admin.piece.difficulty.description",
            "The difficulty a player gets in this arena\nwhen they have chosen none of their own."),
    MENU_ADMIN_PIECE_THEME_TITLE("menu.admin.piece.theme.title", "Palette"),
    MENU_ADMIN_PIECE_THEME_DESCRIPTION(
            "menu.admin.piece.theme.description",
            "The blocks this arena is built from\nwhen a player has chosen no palette."),
    MENU_ADMIN_TOGGLE_TITLE("menu.admin.toggle-title", "Open to players"),
    MENU_ADMIN_TOGGLE_DESCRIPTION(
            "menu.admin.toggle-description",
            "Whether a player may join this arena.\nAn arena that is shut is left where it is."),
    MENU_ADMIN_TOGGLE_OPEN("menu.admin.toggle-open", "<cta>Click<subtext> to shut it"),
    MENU_ADMIN_TOGGLE_SHUT("menu.admin.toggle-shut", "<cta>Click<subtext> to open it"),
    MENU_ADMIN_TOGGLE_BLOCKED("menu.admin.toggle-blocked", "<bad>Set every piece first"),
    MENU_ADMIN_BACK_TITLE("menu.admin.back-title", "Back"),
    MENU_ADMIN_BACK_DESCRIPTION("menu.admin.back-description", "Every arena this server has, finished or not."),
    MENU_ADMIN_BACK_ACTION("menu.admin.back-action", "<cta>Click<subtext> for the arena list"),

    COMMAND_NO_PERMISSION("command.no-permission", "<etag:'ERROR'> <body>You do not have permission to do that."),

    COMMAND_PLAYER_ONLY("command.player-only", "<etag:'ERROR'> <body>Only a player can run this command."),
    COMMAND_INVALID_VALUE(
            "command.invalid-value",
            "<etag:'ERROR'> <body><value><input><body> is not a valid <value><argument><body>."),
    COMMAND_INVALID_VALUE_WHY(
            "command.invalid-value-why",
            "<etag:'ERROR'> <body><value><input><body> is not a valid <value><argument><body>: <subtext><reason>"),
    COMMAND_NOT_ONE_OF(
            "command.not-one-of",
            "<etag:'ERROR'> <body><value><input><body> is not a valid <value><argument><body>. Try one of <value><allowed><body>."),
    COMMAND_INVALID_ARGUMENT("command.invalid-argument", "<etag:'ERROR'> <body><detail>"),
    COMMAND_BAD_ARGUMENT("command.bad-argument", "<etag:'ERROR'> <body>That argument is not valid."),
    COMMAND_INTERNAL_ERROR(
            "command.internal-error",
            "<etag:'ERROR'> <body>Something went wrong while running this command. The console holds the reason."),
    COMMAND_ON_COOLDOWN(
            "command.on-cooldown", "<etag:'ERROR'> <body>Wait <value><time><body> before you use this again."),
    COMMAND_USAGE_HEADER("command.usage-header", "<h:'Usage'>"),
    COMMAND_HELP_HEADER(
            "command.help-header", "<h:'Help'> <dim>/<value><command> <dim>(<value><page><dim>/<value><pages><dim>)"),
    COMMAND_HELP_ENTRY("command.help-entry", "<value>/<command><dim><arguments> • <subtext><description>"),
    COMMAND_HELP_ENTRY_BARE("command.help-entry-bare", "<value>/<command><dim><arguments>"),
    COMMAND_HELP_FILL_HINT("command.help-fill-hint", "<subtext>Click to write this command."),
    COMMAND_HELP_PAGE_HINT("command.help-page-hint", "<subtext>Page <value><page>"),
    COMMAND_HELP_PREVIOUS("command.help-previous", "<value>« previous"),
    COMMAND_HELP_NEXT("command.help-next", "<value>next »"),

    DOCTOR_HEADER("admin.doctor.header", "<h:'How this plugin is'>"),
    DOCTOR_OK("admin.doctor.ok", "<good>ok<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WARN("admin.doctor.warn", "<warn>warn<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_FAIL("admin.doctor.fail", "<bad>fail<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WELL("admin.doctor.well", "<tag:'PARKOUR'> <body>Everything answered."),
    DOCTOR_UNWELL(
            "admin.doctor.unwell",
            "<etag:'ERROR'> <body>Something is wrong above. The console carries the whole of it."),
    DOCTOR_CHECK_STORAGE("admin.doctor.check.storage", "storage"),
    DOCTOR_CHECK_WINDOWS("admin.doctor.check.windows", "menus"),
    DOCTOR_CHECK_PLACEHOLDERS("admin.doctor.check.placeholders", "placeholders"),
    DOCTOR_STORAGE_ANSWERED("admin.doctor.storage.answered", "the database answered: <where>"),
    DOCTOR_STORAGE_SILENT(
            "admin.doctor.storage.silent", "the storage did not answer, so runs, times and records are not saved"),
    DOCTOR_WINDOWS_NONE("admin.doctor.windows.none", "no menu file was read, so no menu can open"),
    DOCTOR_WINDOWS_READ("admin.doctor.windows.read", "<count> read"),
    DOCTOR_PLACEHOLDERS_PUBLISHED("admin.doctor.placeholders.published", "published"),
    DOCTOR_PLACEHOLDERS_ABSENT(
            "admin.doctor.placeholders.absent",
            "PlaceholderAPI is not on this server, so our placeholders show nothing; the rest works");

    public static Keys of(ArenaDefinition.Fault fault) {
        return switch (fault) {
            case START_OUTSIDE_BOUNDARY -> ARENA_FAULT_START_OUTSIDE_BOUNDARY;
        };
    }

    public static final String DOCTOR_CHECKS = "admin.doctor.check";

    private final String path;
    private final String defaultTemplate;

    Keys(String path, String defaultTemplate) {
        this.path = path;
        this.defaultTemplate = defaultTemplate;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String defaultTemplate() {
        return defaultTemplate;
    }
}
