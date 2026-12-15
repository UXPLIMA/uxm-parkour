package com.uxplima.parkour.adapter.outbound;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Material;

import org.jspecify.annotations.Nullable;

public final class Materials {

    private final Map<String, Material> resolved = new ConcurrentHashMap<>();

    public Material resolve(String name, Material fallback) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(fallback, "fallback");
        Material cached = resolved.get(name);
        if (cached != null) {
            return cached;
        }
        @Nullable Material matched = Material.matchMaterial(name);
        Material answer = matched == null || !matched.isBlock() || matched.isAir() ? fallback : matched;
        resolved.put(name, answer);
        return answer;
    }

    public Material resolveItem(String name, Material fallback) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(fallback, "fallback");
        @Nullable Material matched = Material.matchMaterial(name);
        return matched == null || matched.isAir() ? fallback : matched;
    }
}
