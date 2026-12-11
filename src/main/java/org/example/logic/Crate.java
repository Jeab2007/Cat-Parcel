package org.example.logic;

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

    public abstract Position destination(Board board, Direction direction);
}
