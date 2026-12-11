package org.logic;

public final class CardboardCrate extends Crate {
    public CardboardCrate(Position start) {
        super(start);
    }

    @Override
    public Position destination(Board board, Direction direction) {
        return oneCell(board, direction);
    }
}
