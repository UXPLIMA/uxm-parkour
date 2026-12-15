package com.uxplima.parkour.adapter.outbound;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.uxplima.parkour.application.port.RunEffects;
import com.uxplima.parkour.domain.BlockPosition;
import com.uxplima.uxmlib.common.Sounds;
import com.uxplima.uxmlib.particle.ParticleOptions;
import com.uxplima.uxmlib.particle.Particles;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class BukkitRunEffects implements RunEffects {

    private final Server server;
    private final RegionWork work;
    private final PluginSettings settings;
    private final Logger logger;
    private final Map<String, Boolean> unreadable = new ConcurrentHashMap<>();

    public BukkitRunEffects(Server server, RegionWork work, PluginSettings settings, Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.work = Objects.requireNonNull(work, "work");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public void jumped(UUID player, String world, BlockPosition at, int streak) {
        PluginSettings.Cue cue = settings.current().feedback().jump();
        playFor(player, at, cue.sound(), streak);
        spawn(world, at, cue.particles());
    }

    @Override
    public void blockPlaced(String world, BlockPosition at) {
        PluginSettings.Cue cue = settings.current().feedback().blockPlaced();
        playAt(world, at, cue.sound());
        spawn(world, at, cue.particles());
    }

    @Override
    public void blockRemoved(String world, BlockPosition at) {
        PluginSettings.Cue cue = settings.current().feedback().blockRemoved();
        playAt(world, at, cue.sound());
        spawn(world, at, cue.particles());
    }

    private void playFor(UUID player, BlockPosition at, PluginSettings.SoundCue cue, int streak) {
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return;
        }
        World world = online.getWorld();
        playTo(online, new Location(world, at.x() + 0.5d, at.y() + 1.0d, at.z() + 0.5d), cue, streak);
    }

    private void playAt(String worldName, BlockPosition at, PluginSettings.SoundCue cue) {
        if (!cue.enabled()) {
            return;
        }
        @Nullable World world = server.getWorld(worldName);
        if (world == null) {
            return;
        }
        Optional<Sound> sound = Sounds.resolve(cue.key());
        if (sound.isEmpty()) {
            warnUnknown(cue.key());
            return;
        }
        Location where = new Location(world, at.x() + 0.5d, at.y() + 0.5d, at.z() + 0.5d);
        work.atLocation(where, () -> world.playSound(where, sound.get(), cue.volume(), cue.pitch()));
    }

    private void playTo(Player player, Location where, PluginSettings.SoundCue cue, int streak) {
        if (!cue.enabled()) {
            return;
        }
        Optional<Sound> sound = Sounds.resolve(cue.key());
        if (sound.isEmpty()) {
            warnUnknown(cue.key());
            return;
        }
        float pitch = cue.pitchFor(streak);
        work.forEntity(player, () -> player.playSound(where, sound.get(), cue.volume(), pitch));
    }

    private void spawn(String worldName, BlockPosition at, PluginSettings.ParticleCue cue) {
        if (!cue.enabled() || cue.count() == 0) {
            return;
        }
        @Nullable World world = server.getWorld(worldName);
        if (world == null) {
            return;
        }
        if (unreadable.containsKey(cue.key())) {
            return;
        }
        Location where = new Location(world, at.x() + 0.5d, at.y() + 1.2d, at.z() + 0.5d);
        Optional<ParticleOptions> particle = ParticleOptions.parse(withoutNamespace(cue.key()), where);
        if (particle.isEmpty()) {
            unreadable.put(cue.key(), Boolean.TRUE);
            warnUnknown(cue.key());
            return;
        }
        work.atLocation(
                where,
                () -> Particles.spawn(
                        world,
                        where,
                        particle.get(),
                        cue.count(),
                        cue.spread(),
                        cue.spread(),
                        cue.spread(),
                        cue.speed()));
    }

    private static String withoutNamespace(String key) {
        String value = key.strip();
        int space = value.indexOf(' ');
        String name = space < 0 ? value : value.substring(0, space);
        String rest = space < 0 ? "" : value.substring(space);
        return (name.contains(":") ? name.substring(name.indexOf(':') + 1) : name) + rest;
    }

    private void warnUnknown(String key) {
        logger.warn("Ignoring an effect the server does not know, or whose data cannot be read: {}", key);
    }
}
