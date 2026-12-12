package org.logic;

/** Cargo crate that slides through up to two clear cells on each push. */
public final class CargoCrate extends Crate {
    /**
     * Creates the parcel at its starting cell.
     *
     * @param start the initial position
     */
    public CargoCrate(Position start) {
        super(start);
    }

    @Override
    public Position destination(Board board, Direction direction) {
        Position first = oneCell(board, direction);
        if (first.equals(position())) return first;

        Position second = first.step(direction);
        return board.isFree(second) ? second : first;
    }
}
