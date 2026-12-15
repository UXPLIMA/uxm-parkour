package com.uxplima.parkour.domain;

import java.util.Objects;

public record SessionItem(SessionAction action, int slot, String material) {

    public SessionItem {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(material, "material");
        if (slot < 0 || slot > 40) {
            throw new IllegalArgumentException("a slot must be between 0 and 40, got: " + slot);
        }
    }
}
