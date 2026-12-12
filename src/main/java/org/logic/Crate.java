package org.logic;

/** A parcel has a position; each kind decides where one push will stop. */
public abstract class Crate {
    private Position position;

    /**
     * Initializes a parcel at its starting cell.
     *
     * @param start the initial position
     */
    protected Crate(Position start) {
        position = start;
    }

    /**
     * Returns the parcel position.
     *
     * @return the current cell
     */
    public Position position() {
        return position;
    }

    /**
     * Updates the crate position after the board validates a move or reverses a step.
     *
     * @param destination the position to store
     */
    void moveTo(Position destination) {
        position = destination;
    }

    /**
     * Checks one adjacent cell using the board collision rules.
     *
     * @param board the board used for collision checks
     * @param direction the push direction
     * @return the adjacent cell if free, or the current cell if blocked
     */
    protected final Position oneCell(Board board, Direction direction) {
        Position next = position.step(direction);
        return board.isFree(next) ? next : position;
    }

    /**
     * Computes where one push would stop without changing the board.
     *
     * @param board the board used for collision checks
     * @param direction the push direction
     * @return the candidate stopping cell, or the current cell if the push cannot move the crate
     */
    public abstract Position destination(Board board, Direction direction);
}
