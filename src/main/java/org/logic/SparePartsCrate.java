package org.logic;

public final class SparePartsCrate extends Crate {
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
