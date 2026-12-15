package com.uxplima.parkour.application.port;

import java.util.List;
import java.util.Optional;

import com.uxplima.parkour.domain.Arena;
import com.uxplima.parkour.domain.ArenaDefinition;

public interface ArenaRepository {

    Optional<Arena> find(String name);

    List<Arena> all();

    Optional<ArenaDefinition> definition(String id);

    List<ArenaDefinition> definitions();

    void save(ArenaDefinition definition);

    boolean delete(String id);
}
