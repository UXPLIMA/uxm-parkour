package com.uxplima.parkour.application.port;

import java.util.List;
import java.util.Optional;

import com.uxplima.parkour.domain.Difficulty;
import com.uxplima.parkour.domain.RunRules;
import com.uxplima.parkour.domain.SessionItem;
import com.uxplima.parkour.domain.Theme;

public interface ParkourRules {

    Optional<Difficulty> difficulty(String id);

    Difficulty defaultDifficulty();

    Optional<Theme> theme(String id);

    Theme defaultTheme();

    List<Theme> themes();

    List<Difficulty> difficulties();

    RunRules runRules();

    List<SessionItem> sessionItems();
}
