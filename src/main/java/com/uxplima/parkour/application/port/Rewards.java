package com.uxplima.parkour.application.port;

import java.util.List;
import java.util.UUID;

import com.uxplima.parkour.domain.MoneyGrant;

public interface Rewards {

    boolean grant(UUID player, List<MoneyGrant> money);
}
