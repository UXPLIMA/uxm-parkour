package com.uxplima.parkour.application.port;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.uxplima.parkour.domain.SessionItem;

public interface InventoryVault {

    void store(UUID player);

    boolean restore(UUID player);

    boolean holds(UUID player);

    Set<UUID> holders();

    void equip(UUID player, List<SessionItem> items);
}
