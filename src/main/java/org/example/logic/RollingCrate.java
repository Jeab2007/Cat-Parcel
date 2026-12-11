package org.example.logic;

public final class RollingCrate extends Crate {
    public RollingCrate(Position start) {
        super(start);
    }

    @Override
    public Position destination(Board board, Direction direction) {
        Position stop = position();
        while (board.isFree(stop.step(direction))) {
            stop = stop.step(direction);
        }
        return stop;
    }
}
