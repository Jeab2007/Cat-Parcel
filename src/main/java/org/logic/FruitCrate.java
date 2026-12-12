package org.logic;

/** Fruit crate that can be pushed one cell to the left or right. */
public final class FruitCrate extends Crate {
    /**
     * Creates the parcel at its starting cell.
     *
     * @param start the initial position
     */
    public FruitCrate(Position start) {
        super(start);
    }

    @Override
    public Position destination(Board board, Direction direction) {
        if (direction == Direction.UP || direction == Direction.DOWN) {
            return position();
        }
        return oneCell(board, direction);
    }
}
