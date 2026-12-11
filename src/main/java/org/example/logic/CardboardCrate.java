package org.example.logic;

public final class CardboardCrate extends Crate {
    public CardboardCrate(Position start) {
        super(start);
    }

    @Override
    public Position destination(Board board, Direction direction) {
        Position next = position().step(direction);
        return board.isFree(next) ? next : position();
    }
}
