package com.uxplima.parkour.adapter.inbound.listener;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

import com.uxplima.parkour.adapter.outbound.PluginSettings;
import com.uxplima.parkour.adapter.outbound.RewardMoney;
import com.uxplima.parkour.application.AdvanceRun;
import com.uxplima.parkour.application.EndRun;
import com.uxplima.parkour.application.ParkourSession;
import com.uxplima.parkour.application.ParkourSessions;
import com.uxplima.parkour.application.RestartRun;
import com.uxplima.parkour.application.message.Keys;
import com.uxplima.parkour.domain.BlockPosition;
import com.uxplima.parkour.domain.Milestone;
import com.uxplima.parkour.domain.SessionAction;
import com.uxplima.parkour.domain.SessionItem;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class RunListener implements Listener {

    private final ParkourSessions sessions;
    private final AdvanceRun advanceRun;
    private final EndRun endRun;
    private final RestartRun restartRun;
    private final PluginSettings settings;
    private final Messages messages;
    private final RunMoments moments;

    public RunListener(
            ParkourSessions sessions,
            AdvanceRun advanceRun,
            EndRun endRun,
            RestartRun restartRun,
            PluginSettings settings,
            Messages messages,
            RunMoments moments) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.advanceRun = Objects.requireNonNull(advanceRun, "advanceRun");
        this.endRun = Objects.requireNonNull(endRun, "endRun");
        this.restartRun = Objects.requireNonNull(restartRun, "restartRun");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.moments = Objects.requireNonNull(moments, "moments");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!sessions.contains(player.getUniqueId())) {
            return;
        }
        Location to = event.getTo();
        Location from = event.getFrom();
        if (to.getBlockX() == from.getBlockX()
                && to.getBlockY() == from.getBlockY()
                && to.getBlockZ() == from.getBlockZ()) {
            return;
        }
        BlockPosition under = new BlockPosition(to.getBlockX(), to.getBlockY() - 1, to.getBlockZ());
        report(player, advanceRun.run(player.getUniqueId(), under, to.getY()));
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        endRun.run(event.getPlayer().getUniqueId(), EndRun.Reason.QUIT);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && sessions.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (sessions.contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player && sessions.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        if (sessions.contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(org.bukkit.event.player.PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Optional<ParkourSession> session = sessions.find(player.getUniqueId());
        if (session.isEmpty() || !event.getAction().isRightClick()) {
            return;
        }
        int slot = player.getInventory().getHeldItemSlot();
        @org.jspecify.annotations.Nullable ItemStack held = player.getInventory().getItem(slot);
        if (held == null) {
            return;
        }
        for (SessionItem item : settings.sessionItems()) {
            if (item.slot() != slot) {
                continue;
            }
            event.setCancelled(true);
            use(player, item.action());
            return;
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (isProtected(event.getBlock().getLocation()) && !event.getPlayer().hasPermission("uxmparkour.admin.build")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (isProtected(event.getBlock().getLocation()) && !event.getPlayer().hasPermission("uxmparkour.admin.build")) {
            event.setCancelled(true);
        }
    }

    private void use(Player player, SessionAction action) {
        if (action == SessionAction.LEAVE) {
            if (endRun.run(player.getUniqueId(), EndRun.Reason.LEFT) instanceof EndRun.Outcome.Ended ended) {
                messages.send(player, Keys.LEFT, Text.placeholder("jumps", String.valueOf(ended.jumps())));
            }
            return;
        }
        if (restartRun.run(player.getUniqueId()) instanceof RestartRun.Outcome.Restarted restarted) {
            messages.send(player, Keys.RESTARTED, Text.placeholder("jumps", String.valueOf(restarted.previousJumps())));
        }
    }

    private boolean isProtected(Location where) {
        if (!settings.current().protectArena()) {
            return false;
        }
        BlockPosition position = new BlockPosition(where.getBlockX(), where.getBlockY(), where.getBlockZ());
        String world = where.getWorld().getName();
        return sessions.all().stream()
                .map(ParkourSession::arena)
                .anyMatch(
                        arena -> arena.world().equals(world) && arena.boundary().contains(position));
    }

    private void report(Player player, AdvanceRun.Outcome outcome) {
        switch (outcome) {
            case AdvanceRun.Outcome.Nothing ignored -> {}
            case AdvanceRun.Outcome.Advanced advanced -> announce(player, advanced);
            case AdvanceRun.Outcome.Fell fell -> {
                moments.fire(
                        player,
                        settings.current().effects().fell(),
                        Text.placeholder("jumps", String.valueOf(fell.jumps())));
                summarise(player, fell.ending());
            }
            case AdvanceRun.Outcome.Exhausted exhausted -> {
                moments.fire(
                        player,
                        settings.current().effects().exhausted(),
                        Text.placeholder("jumps", String.valueOf(exhausted.jumps())));
                summarise(player, exhausted.ending());
            }
        }
    }

    private void announce(Player player, AdvanceRun.Outcome.Advanced advanced) {
        Optional<Milestone> milestone = advanced.milestone();
        if (milestone.isEmpty()) {
            return;
        }
        Milestone reached = milestone.get();
        String jumps = String.valueOf(reached.jumps());
        if (!advanced.rewardPaid() && reached.paysMoney()) {
            messages.send(player, Keys.MILESTONE_NO_ECONOMY, Text.placeholder("jumps", jumps));
        } else {
            moments.fire(
                    player,
                    settings.current().effects().milestone(),
                    Text.placeholder("jumps", jumps),
                    Text.placeholder("reward", RewardMoney.written(reached.money())));
        }
        if (reached.broadcast()) {
            moments.fire(
                    player,
                    settings.current().effects().broadcast(),
                    Text.placeholder("player", player.getName()),
                    Text.placeholder("jumps", jumps));
        }
    }

    private void summarise(Player player, EndRun.Outcome ending) {
        if (!(ending instanceof EndRun.Outcome.Ended ended)) {
            return;
        }
        if (ended.isPersonalBest()) {
            moments.fire(
                    player,
                    settings.current().effects().personalBest(),
                    Text.placeholder("jumps", String.valueOf(ended.jumps())),
                    Text.placeholder("best", String.valueOf(ended.bestRun())));
            return;
        }
        messages.send(
                player,
                Keys.RUN_SUMMARY,
                Text.placeholder("best", String.valueOf(ended.bestRun())),
                Text.placeholder("jumps", String.valueOf(ended.jumps())));
    }
}
