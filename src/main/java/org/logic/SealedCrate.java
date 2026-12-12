package org.logic;

/** Crate that becomes fixed once it reaches a compatible delivery pad. */
public final class SealedCrate extends Crate {
    /**
     * Creates the parcel at its starting cell.
     *
     * @param start the initial position
     */
    public SealedCrate(Position start) {
        super(start);
    }

    @Override
    public Position destination(Board board, Direction direction) {
        if (board.isDelivered(this)) return position();
        return oneCell(board, direction);
    }
}
