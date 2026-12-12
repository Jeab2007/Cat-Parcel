package org.logic;

/** Spare-parts crate that can be pushed one cell up or down. */
public final class SparePartsCrate extends Crate {
    /**
     * Creates the parcel at its starting cell.
     *
     * @param start the initial position
     */
    public SparePartsCrate(Position start) {
        super(start);
    }

    @Override
    public Position destination(Board board, Direction direction) {
        if (direction == Direction.LEFT || direction == Direction.RIGHT) {
            return position();
        }
        return oneCell(board, direction);
    }
}
