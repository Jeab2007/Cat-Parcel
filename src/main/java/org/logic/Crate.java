package org.logic;

/** A parcel has a position; each kind decides where one push will stop. */
public abstract class Crate {
    private Position position;

    protected Crate(Position start) {
        position = start;
    }

    public Position position() {
        return position;
    }

    // Only the rules package moves a crate, after Board has checked the push.
    void moveTo(Position destination) {
        position = destination;
    }

    protected final Position oneCell(Board board, Direction direction) {
        Position next = position.step(direction);
        return board.isFree(next) ? next : position;
    }

    public abstract Position destination(Board board, Direction direction);
}
