package com.uxplima.parkour.application.port;

import java.util.UUID;

import com.uxplima.parkour.domain.BlockPosition;

public interface RunEffects {

    void jumped(UUID player, String world, BlockPosition at, int streak);

    void blockPlaced(String world, BlockPosition at);

    void blockRemoved(String world, BlockPosition at);
}
