package com.uxplima.parkour.domain;

import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

public record Theme(String id, String icon, List<String> materials) {

    public Theme {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(icon, "icon");
        Objects.requireNonNull(materials, "materials");
        if (id.isBlank()) {
            throw new IllegalArgumentException("a theme id must not be blank");
        }
        if (materials.isEmpty()) {
            throw new IllegalArgumentException(id + ": a theme needs at least one material");
        }
        materials = List.copyOf(materials);
    }

    public String materialAt(RandomGenerator random) {
        Objects.requireNonNull(random, "random");
        return materials.get(random.nextInt(materials.size()));
    }
}
