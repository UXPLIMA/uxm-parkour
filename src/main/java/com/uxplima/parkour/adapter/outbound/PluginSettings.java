package com.uxplima.parkour.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.parkour.application.port.ParkourRules;
import com.uxplima.parkour.domain.Difficulty;
import com.uxplima.parkour.domain.FallRule;
import com.uxplima.parkour.domain.Milestone;
import com.uxplima.parkour.domain.Milestones;
import com.uxplima.parkour.domain.RunRules;
import com.uxplima.parkour.domain.SessionAction;
import com.uxplima.parkour.domain.SessionItem;
import com.uxplima.parkour.domain.Theme;
import com.uxplima.uxmlib.board.BoardSettings;
import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import org.jspecify.annotations.Nullable;

public final class PluginSettings implements ParkourRules {

    private static final String[] OPERATOR_LISTS = {"difficulties", "themes", "milestones"};

    public static boolean bringUpToDate(Path file, ClassLoader resources) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(resources, "resources");
        if (!Files.isRegularFile(file)) {
            return false;
        }
        return HoconConfig.load(file).mergeDefaults("config.conf", resources, OPERATOR_LISTS);
    }

    public record SoundCue(boolean enabled, String key, float volume, float pitch, float pitchStep, float maxPitch) {

        public SoundCue {
            Objects.requireNonNull(key, "key");
        }

        public float pitchFor(int streak) {
            if (pitchStep == 0.0f) {
                return pitch;
            }
            return Math.min(maxPitch, pitch + pitchStep * streak);
        }
    }

    public record ParticleCue(boolean enabled, String key, int count, double spread, double speed) {

        public ParticleCue {
            Objects.requireNonNull(key, "key");
            if (count < 0) {
                throw new IllegalArgumentException("a particle count must not be negative, got: " + count);
            }
        }
    }

    public record Cue(SoundCue sound, ParticleCue particles) {

        public Cue {
            Objects.requireNonNull(sound, "sound");
            Objects.requireNonNull(particles, "particles");
        }
    }

    public record Feedback(Cue jump, Cue blockPlaced, Cue blockRemoved) {

        public Feedback {
            Objects.requireNonNull(jump, "jump");
            Objects.requireNonNull(blockPlaced, "blockPlaced");
            Objects.requireNonNull(blockRemoved, "blockRemoved");
        }
    }

    public record Effects(
            List<String> fell,
            List<String> exhausted,
            List<String> milestone,
            List<String> broadcast,
            List<String> personalBest) {

        public Effects {
            fell = List.copyOf(Objects.requireNonNull(fell, "fell"));
            exhausted = List.copyOf(Objects.requireNonNull(exhausted, "exhausted"));
            milestone = List.copyOf(Objects.requireNonNull(milestone, "milestone"));
            broadcast = List.copyOf(Objects.requireNonNull(broadcast, "broadcast"));
            personalBest = List.copyOf(Objects.requireNonNull(personalBest, "personalBest"));
        }
    }

    public record Economy(java.time.Duration treasuryWait) {

        public Economy {
            Objects.requireNonNull(treasuryWait, "treasuryWait");
            if (treasuryWait.isZero() || treasuryWait.isNegative()) {
                throw new IllegalArgumentException("economy.treasury-wait-ms must be positive, got: " + treasuryWait);
            }
        }
    }

    public record Snapshot(
            LanguageSettings language,
            StorageSettings storage,
            Duration syncEvery,
            Economy economy,
            BoardSettings leaderboard,
            Map<String, Difficulty> difficulties,
            String defaultDifficulty,
            Map<String, Theme> themes,
            String defaultTheme,
            RunRules runRules,
            List<SessionItem> sessionItems,
            Feedback feedback,
            Effects effects,
            boolean protectArena,
            boolean announceSeed) {

        public Snapshot {
            Objects.requireNonNull(language, "language");
            Objects.requireNonNull(storage, "storage");
            Objects.requireNonNull(syncEvery, "syncEvery");
            Objects.requireNonNull(economy, "economy");
            Objects.requireNonNull(leaderboard, "leaderboard");
            Objects.requireNonNull(runRules, "runRules");
            Objects.requireNonNull(feedback, "feedback");
            Objects.requireNonNull(effects, "effects");
            difficulties = Map.copyOf(Objects.requireNonNull(difficulties, "difficulties"));
            themes = Map.copyOf(Objects.requireNonNull(themes, "themes"));
            sessionItems = List.copyOf(Objects.requireNonNull(sessionItems, "sessionItems"));
            Objects.requireNonNull(defaultDifficulty, "defaultDifficulty");
            Objects.requireNonNull(defaultTheme, "defaultTheme");
            if (!difficulties.containsKey(defaultDifficulty)) {
                throw new IllegalArgumentException(
                        "default-difficulty names a difficulty that is not defined: " + defaultDifficulty);
            }
            if (!themes.containsKey(defaultTheme)) {
                throw new IllegalArgumentException("default-theme names a theme that is not defined: " + defaultTheme);
            }
        }
    }

    private final Path file;

    private volatile Snapshot current;

    public PluginSettings(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.current = read();
    }

    public Snapshot current() {
        return current;
    }

    private final List<Runnable> afterReload = new ArrayList<>();

    public void afterReload(Runnable action) {
        afterReload.add(Objects.requireNonNull(action, "action"));
    }

    public void reload() {
        this.current = read();
        for (Runnable action : afterReload) {
            action.run();
        }
    }

    @Override
    public Optional<Difficulty> difficulty(String id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(current.difficulties().get(id.toLowerCase(Locale.ROOT)));
    }

    @Override
    public Difficulty defaultDifficulty() {
        Snapshot snapshot = current;
        return Objects.requireNonNull(snapshot.difficulties().get(snapshot.defaultDifficulty()));
    }

    @Override
    public Optional<Theme> theme(String id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(current.themes().get(id.toLowerCase(Locale.ROOT)));
    }

    @Override
    public Theme defaultTheme() {
        Snapshot snapshot = current;
        return Objects.requireNonNull(snapshot.themes().get(snapshot.defaultTheme()));
    }

    @Override
    public List<Theme> themes() {
        return List.copyOf(current.themes().values());
    }

    @Override
    public List<Difficulty> difficulties() {
        return List.copyOf(current.difficulties().values());
    }

    @Override
    public RunRules runRules() {
        return current.runRules();
    }

    @Override
    public List<SessionItem> sessionItems() {
        return current.sessionItems();
    }

    private Snapshot read() {
        HoconConfig config = HoconConfig.load(file);
        return new Snapshot(
                language(config),
                readStorage(config),
                DataSynchronizers.every(config, "storage"),
                readEconomy(config),
                BoardSettings.read(config, "leaderboard"),
                readDifficulties(config),
                config.getString("run.default-difficulty", "normal").toLowerCase(Locale.ROOT),
                readThemes(config),
                config.getString("run.default-theme", "stone").toLowerCase(Locale.ROOT),
                readRunRules(config),
                readSessionItems(config),
                readFeedback(config),
                readEffects(config),
                config.getBoolean("run.protect-arena", true),
                config.getBoolean("run.announce-seed", false));
    }

    private static Economy readEconomy(HoconConfig config) {
        return new Economy(java.time.Duration.ofMillis(config.getLong("economy.treasury-wait-ms", 250L)));
    }

    private static StorageSettings readStorage(HoconConfig config) {
        return StorageSettings.read(config, "storage", "parkour.db", "uxmparkour_");
    }

    private static Map<String, Difficulty> readDifficulties(HoconConfig config) {
        Map<String, Difficulty> found = new LinkedHashMap<>();
        for (String id : config.keys("difficulties")) {
            String base = "difficulties." + id + ".";
            found.put(
                    id.toLowerCase(Locale.ROOT),
                    Difficulty.of(
                            id.toLowerCase(Locale.ROOT),
                            config.getInt(base + "min-forward", 2),
                            config.getInt(base + "max-forward", 4),
                            config.getInt(base + "max-sideways", 2),
                            config.getInt(base + "min-rise", -1),
                            config.getInt(base + "max-rise", 1)));
        }
        if (found.isEmpty()) {
            throw new IllegalArgumentException("the difficulties section is empty; a run needs at least one");
        }
        return found;
    }

    private static Map<String, Theme> readThemes(HoconConfig config) {
        Map<String, Theme> found = new LinkedHashMap<>();
        for (String id : config.keys("themes")) {
            String base = "themes." + id + ".";
            List<String> materials = config.getList(base + "materials", String.class);
            found.put(
                    id.toLowerCase(Locale.ROOT),
                    new Theme(
                            id.toLowerCase(Locale.ROOT),
                            config.getString(base + "icon", materials.isEmpty() ? "STONE" : materials.getFirst()),
                            materials));
        }
        if (found.isEmpty()) {
            throw new IllegalArgumentException("the themes section is empty; a run needs at least one");
        }
        return found;
    }

    private static RunRules readRunRules(HoconConfig config) {
        return new RunRules(
                config.getInt("run.blocks-ahead", 4),
                config.getInt("run.blocks-behind", 2),
                new FallRule(config.getInt("run.max-fall", 6)),
                readMilestones(config));
    }

    private static Milestones readMilestones(HoconConfig config) {
        List<Milestone> found = new ArrayList<>();
        for (String key : config.keys("milestones")) {
            int jumps;
            try {
                jumps = Integer.parseInt(key.trim());
            } catch (NumberFormatException notANumber) {
                throw new IllegalArgumentException("a milestone key must be a jump count, got: " + key, notANumber);
            }
            String base = "milestones." + key + ".";
            found.add(new Milestone(
                    jumps,
                    RewardMoney.read(config.getList(base + "money", String.class), base + "money"),
                    config.getBoolean(base + "broadcast", false)));
        }
        return Milestones.of(found);
    }

    private static List<SessionItem> readSessionItems(HoconConfig config) {
        List<SessionItem> found = new ArrayList<>();
        for (SessionAction action : SessionAction.values()) {
            String base = "session-items." + action.name().toLowerCase(Locale.ROOT) + ".";
            if (!config.getBoolean(base + "enabled", true)) {
                continue;
            }
            found.add(new SessionItem(
                    action,
                    config.getInt(base + "slot", action == SessionAction.RESTART ? 3 : 5),
                    config.getString(base + "material", action == SessionAction.RESTART ? "CLOCK" : "RED_DYE")));
        }
        return found;
    }

    private static final String FALL_SOUND = "[sound] entity.villager.no 0.8 1.0";

    private static final String FALL_PARTICLE = "[particle] cloud 12 0.4";

    private static final String WIN_SOUND = "[sound] entity.player.levelup 0.7 1.2";

    private static final String WIN_PARTICLE = "[particle] happy_villager 16 0.5";

    private static Feedback readFeedback(HoconConfig config) {
        return new Feedback(
                readCue(config, "jump", "minecraft:entity.experience_orb.pickup", "minecraft:crit"),
                readCue(config, "block-placed", "minecraft:block.amethyst_block.place", "minecraft:end_rod"),
                readCue(config, "block-removed", "minecraft:block.stone.break", "minecraft:smoke"));
    }

    private static Effects readEffects(HoconConfig config) {
        return new Effects(
                readActions(config, "fell", List.of("[message] @run.fell", FALL_SOUND, FALL_PARTICLE)),
                readActions(config, "exhausted", List.of("[message] @run.exhausted")),
                readActions(config, "milestone", List.of("[message] @milestone.reached", WIN_SOUND, WIN_PARTICLE)),
                readActions(config, "broadcast", List.of("[broadcast] @milestone.broadcast")),
                readActions(config, "personal-best", List.of("[message] @run.personal-best", WIN_SOUND)));
    }

    private static List<String> readActions(HoconConfig config, String name, List<String> shipped) {
        if (config.nodeAt("effects", name).virtual()) {
            return shipped;
        }
        return List.copyOf(config.getList("effects." + name, String.class));
    }

    private static Cue readCue(HoconConfig config, String name, String defaultSound, String defaultParticle) {
        String base = "feedback." + name + ".";
        SoundCue sound = new SoundCue(
                config.getBoolean(base + "sound.enabled", true),
                config.getString(base + "sound.key", defaultSound),
                (float) config.getDouble(base + "sound.volume", 0.6d),
                (float) config.getDouble(base + "sound.pitch", 1.0d),
                (float) config.getDouble(base + "sound.pitch-step", 0.0d),
                (float) config.getDouble(base + "sound.max-pitch", 2.0d));
        ParticleCue particles = new ParticleCue(
                config.getBoolean(base + "particles.enabled", true),
                config.getString(base + "particles.key", defaultParticle),
                config.getInt(base + "particles.count", 6),
                config.getDouble(base + "particles.spread", 0.3d),
                config.getDouble(base + "particles.speed", 0.02d));
        return new Cue(sound, particles);
    }

    private static LanguageSettings language(HoconConfig config) {
        return new LanguageSettings(
                localeOf(config.getString("language.default", "en"), Locale.ENGLISH),
                config.getBoolean("language.follow-client", true),
                forcedLocale(config.getString("language.force", "")));
    }

    private static @Nullable Locale forcedLocale(String tag) {
        return tag.isBlank() ? null : localeOf(tag, Locale.ENGLISH);
    }

    private static Locale localeOf(String tag, Locale fallback) {
        Locale locale = Locale.forLanguageTag(tag.trim().replace('_', '-'));
        return locale.getLanguage().isEmpty() ? fallback : locale;
    }
}
