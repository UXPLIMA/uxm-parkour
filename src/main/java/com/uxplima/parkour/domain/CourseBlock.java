package com.uxplima.parkour.domain;

import java.util.Objects;

public record CourseBlock(BlockPosition position, String material) {

    public CourseBlock {
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(material, "material");
    }
}
