package org.logic;

public final class CargoCrate extends Crate {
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
