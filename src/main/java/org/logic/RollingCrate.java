package org.logic;

/** Wheeled parcel that rolls until the next cell is blocked. */
public final class RollingCrate extends Crate {
    /**
     * Creates the parcel at its starting cell.
     *
     * @param start the initial position
     */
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
