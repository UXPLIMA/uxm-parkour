package com.uxplima.parkour.domain;

public enum Direction {
    NORTH(0, -1),
    EAST(1, 0),
    SOUTH(0, 1),
    WEST(-1, 0);

    private final int forwardX;
    private final int forwardZ;

    Direction(int forwardX, int forwardZ) {
        this.forwardX = forwardX;
        this.forwardZ = forwardZ;
    }

    public Direction right() {
        return switch (this) {
            case NORTH -> EAST;
            case EAST -> SOUTH;
            case SOUTH -> WEST;
            case WEST -> NORTH;
        };
    }

    public Direction left() {
        return right().back();
    }

    public Direction back() {
        return switch (this) {
            case NORTH -> SOUTH;
            case EAST -> WEST;
            case SOUTH -> NORTH;
            case WEST -> EAST;
        };
    }

    public BlockPosition apply(BlockPosition from, JumpOffset jump) {
        int rightX = -forwardZ;
        int rightZ = forwardX;
        return from.plus(
                forwardX * jump.forward() + rightX * jump.sideways(),
                jump.rise(),
                forwardZ * jump.forward() + rightZ * jump.sideways());
    }
}
