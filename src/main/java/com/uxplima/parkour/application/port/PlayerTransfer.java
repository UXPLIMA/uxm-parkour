package com.uxplima.parkour.application.port;

import java.util.UUID;

import com.uxplima.parkour.domain.BlockPosition;

public interface PlayerTransfer {

    void rememberOrigin(UUID player);

    boolean returnToOrigin(UUID player);

    void standOn(UUID player, String world, BlockPosition block);
}
