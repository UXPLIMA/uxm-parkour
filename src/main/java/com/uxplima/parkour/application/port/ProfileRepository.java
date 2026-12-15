package com.uxplima.parkour.application.port;

import java.util.Optional;
import java.util.UUID;

import com.uxplima.parkour.domain.ParkourProfile;

public interface ProfileRepository {

    ParkourProfile find(UUID player);

    void save(ParkourProfile profile);

    Optional<ParkourProfile> named(String name);

    void clearStats(UUID player);
}
