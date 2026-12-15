package com.uxplima.parkour.adapter.outbound;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.uxplima.parkour.application.port.PlayerTransfer;
import com.uxplima.parkour.domain.BlockPosition;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class BukkitPlayerTransfer implements PlayerTransfer {

    private final Server server;
    private final RegionWork work;
    private final Logger logger;
    private final Map<UUID, Location> origins = new ConcurrentHashMap<>();

    public BukkitPlayerTransfer(Server server, RegionWork work, Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.work = Objects.requireNonNull(work, "work");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public void rememberOrigin(UUID player) {
        Objects.requireNonNull(player, "player");
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return;
        }
        @Nullable Location here = online.getLocation();
        if (here != null) {
            origins.putIfAbsent(player, here.clone());
        }
    }

    @Override
    public boolean returnToOrigin(UUID player) {
        Objects.requireNonNull(player, "player");
        @Nullable Location origin = origins.remove(player);
        if (origin == null) {
            return false;
        }
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return false;
        }
        moveTo(online, origin);
        return true;
    }

    @Override
    public void standOn(UUID player, String worldName, BlockPosition block) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(worldName, "worldName");
        Objects.requireNonNull(block, "block");
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return;
        }
        @Nullable World world = server.getWorld(worldName);
        if (world == null) {
            logger.warn("Cannot move a player into the arena: the world {} is not loaded", worldName);
            return;
        }
        Location target = new Location(world, block.x() + 0.5d, block.y() + 1.0d, block.z() + 0.5d);
        @Nullable Location facing = online.getLocation();
        if (facing != null) {
            target.setYaw(facing.getYaw());
            target.setPitch(facing.getPitch());
        }
        moveTo(online, target);
    }

    @SuppressWarnings("FutureReturnValueIgnored")
    private void moveTo(Player player, Location target) {
        work.forEntity(
                player,
                () -> player.teleportAsync(target).whenComplete((moved, failure) -> {
                    if (failure != null) {
                        logger.warn("Cannot move {} to {}", player.getName(), target, failure);
                    }
                }));
    }
}
