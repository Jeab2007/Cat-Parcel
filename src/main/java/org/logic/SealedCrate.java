package org.logic;

public final class SealedCrate extends Crate {
    public SealedCrate(Position start) {
        super(start);
    }

    @Override
    public Position destination(Board board, Direction direction) {
        if (board.isDelivered(this)) return position();
        return oneCell(board, direction);
    }
}
