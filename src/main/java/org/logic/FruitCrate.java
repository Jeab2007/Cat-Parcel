package org.logic;

public final class FruitCrate extends Crate {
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
