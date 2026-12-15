package com.uxplima.parkour.adapter.outbound;

import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.entity.Entity;

import com.uxplima.uxmlib.scheduler.Scheduler;

public final class RegionWork {

    private final Scheduler scheduler;
    private volatile boolean stopping;

    public RegionWork(Scheduler scheduler) {
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    public void stopping() {
        this.stopping = true;
    }

    public void atLocation(Location location, Runnable work) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(work, "work");
        if (stopping) {
            work.run();
            return;
        }
        scheduler.region(location, work);
    }

    public void forEntity(Entity entity, Runnable work) {
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(work, "work");
        if (stopping) {
            work.run();
            return;
        }
        scheduler.entity(entity, work);
    }
}
