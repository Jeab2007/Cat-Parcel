package org.logic;

/** Parcel that moves by one cell when pushed into an empty space. */
public final class CardboardCrate extends Crate {
    /**
     * Creates the parcel at its starting cell.
     *
     * @param start the initial position
     */
    public CardboardCrate(Position start) {
        super(start);
    }

    @Override
    public Position destination(Board board, Direction direction) {
        return oneCell(board, direction);
    }
}
