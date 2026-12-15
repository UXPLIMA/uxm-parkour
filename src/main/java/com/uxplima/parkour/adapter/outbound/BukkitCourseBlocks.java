package com.uxplima.parkour.adapter.outbound;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.World;

import com.uxplima.parkour.application.port.CourseBlocks;
import com.uxplima.parkour.domain.BlockPosition;
import com.uxplima.parkour.domain.CourseBlock;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class BukkitCourseBlocks implements CourseBlocks {

    private final Server server;
    private final RegionWork work;
    private final Materials materials;
    private final Logger logger;

    public BukkitCourseBlocks(Server server, RegionWork work, Materials materials, Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.work = Objects.requireNonNull(work, "work");
        this.materials = Objects.requireNonNull(materials, "materials");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public void placeAll(String worldName, List<CourseBlock> blocks) {
        Objects.requireNonNull(worldName, "worldName");
        Objects.requireNonNull(blocks, "blocks");
        if (blocks.isEmpty()) {
            return;
        }
        @Nullable World world = server.getWorld(worldName);
        if (world == null) {
            logger.warn("Cannot place a course block: the world {} is not loaded", worldName);
            return;
        }
        for (Map.Entry<Long, List<CourseBlock>> chunk :
                groupByChunk(blocks, CourseBlock::position).entrySet()) {
            List<CourseBlock> batch = chunk.getValue();
            work.atLocation(anchorOf(world, batch.getFirst().position()), () -> {
                for (CourseBlock block : batch) {
                    Material material = materials.resolve(block.material(), Material.STONE);
                    world.getBlockAt(
                                    block.position().x(),
                                    block.position().y(),
                                    block.position().z())
                            .setType(material, false);
                }
            });
        }
    }

    @Override
    public void removeAll(String worldName, List<BlockPosition> positions) {
        Objects.requireNonNull(worldName, "worldName");
        Objects.requireNonNull(positions, "positions");
        if (positions.isEmpty()) {
            return;
        }
        @Nullable World world = server.getWorld(worldName);
        if (world == null) {
            logger.warn("Cannot remove a course block: the world {} is not loaded", worldName);
            return;
        }
        for (Map.Entry<Long, List<BlockPosition>> chunk :
                groupByChunk(positions, position -> position).entrySet()) {
            List<BlockPosition> batch = chunk.getValue();
            work.atLocation(anchorOf(world, batch.getFirst()), () -> {
                for (BlockPosition position : batch) {
                    world.getBlockAt(position.x(), position.y(), position.z()).setType(Material.AIR, false);
                }
            });
        }
    }

    private static <T> Map<Long, List<T>> groupByChunk(
            List<T> items, java.util.function.Function<T, BlockPosition> positionOf) {
        Map<Long, List<T>> byChunk = new LinkedHashMap<>();
        for (T item : items) {
            BlockPosition position = positionOf.apply(item);
            long key = ((long) (position.x() >> 4) << 32) ^ (position.z() >> 4 & 0xffffffffL);
            byChunk.computeIfAbsent(key, ignored -> new ArrayList<>()).add(item);
        }
        return byChunk;
    }

    private static Location anchorOf(World world, BlockPosition position) {
        return new Location(world, position.x(), position.y(), position.z());
    }
}
