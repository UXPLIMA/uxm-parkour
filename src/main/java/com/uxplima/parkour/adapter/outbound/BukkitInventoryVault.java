package com.uxplima.parkour.adapter.outbound;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import com.uxplima.parkour.application.message.Keys;
import com.uxplima.parkour.application.port.InventoryVault;
import com.uxplima.parkour.domain.SessionAction;
import com.uxplima.parkour.domain.SessionItem;
import com.uxplima.uxmlib.item.ItemBuilder;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

public final class BukkitInventoryVault implements InventoryVault {

    private static final class Held {

        private final @Nullable ItemStack[] contents;
        private final int heldSlot;

        private Held(@Nullable ItemStack[] contents, int heldSlot) {
            this.contents = contents;
            this.heldSlot = heldSlot;
        }
    }

    private final Server server;
    private final Messages messages;
    private final Materials materials;
    private final Map<UUID, Held> vault = new ConcurrentHashMap<>();

    public BukkitInventoryVault(Server server, Messages messages, Materials materials) {
        this.server = Objects.requireNonNull(server, "server");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.materials = Objects.requireNonNull(materials, "materials");
    }

    @Override
    public void store(UUID player) {
        Objects.requireNonNull(player, "player");
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return;
        }
        PlayerInventory inventory = online.getInventory();
        vault.put(player, new Held(inventory.getContents().clone(), inventory.getHeldItemSlot()));
        inventory.clear();
    }

    @Override
    public boolean restore(UUID player) {
        Objects.requireNonNull(player, "player");
        @Nullable Held held = vault.remove(player);
        if (held == null) {
            return false;
        }
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return false;
        }
        PlayerInventory inventory = online.getInventory();
        inventory.setContents(held.contents);
        inventory.setHeldItemSlot(held.heldSlot);
        return true;
    }

    @Override
    public boolean holds(UUID player) {
        Objects.requireNonNull(player, "player");
        return vault.containsKey(player);
    }

    @Override
    public Set<UUID> holders() {
        return Set.copyOf(vault.keySet());
    }

    @Override
    public void equip(UUID player, List<SessionItem> items) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(items, "items");
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return;
        }
        PlayerInventory inventory = online.getInventory();
        for (SessionItem item : items) {
            inventory.setItem(item.slot(), build(online, item));
        }
    }

    private ItemStack build(Player viewer, SessionItem item) {
        Keys name = item.action() == SessionAction.RESTART ? Keys.ITEM_RESTART_NAME : Keys.ITEM_LEAVE_NAME;
        Keys lore = item.action() == SessionAction.RESTART ? Keys.ITEM_RESTART_LORE : Keys.ITEM_LEAVE_LORE;
        Material fallback = item.action() == SessionAction.RESTART ? Material.CLOCK : Material.RED_DYE;
        return ItemBuilder.of(materials.resolveItem(item.material(), fallback))
                .name(messages.render(viewer, name))
                .lore(messages.render(viewer, lore))
                .vanillaTooltip(false)
                .build();
    }
}
