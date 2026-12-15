package com.uxplima.parkour.domain;

public record BlockPosition(int x, int y, int z) {

    public BlockPosition plus(int dx, int dy, int dz) {
        return new BlockPosition(x + dx, y + dy, z + dz);
    }

    public BlockPosition atHeight(int newY) {
        return new BlockPosition(x, newY, z);
    }

    public long horizontalDistanceSquared(BlockPosition other) {
        long dx = (long) x - other.x;
        long dz = (long) z - other.z;
        return dx * dx + dz * dz;
    }

    public int rise(BlockPosition other) {
        return y - other.y;
    }
}
