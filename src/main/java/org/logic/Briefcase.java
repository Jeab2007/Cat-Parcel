package org.logic;

/** Moves exactly two cells when the entire path is clear. */
public final class Briefcase extends Crate {
    public Briefcase(Position start) {
        super(start);
    }

    @Override
    public Position destination(Board board, Direction direction) {
        Position first = position().step(direction);
        Position second = first.step(direction);
        if (board.isFree(first) && board.isFree(second)) {
            return second;
        }
        return position();
    }
}
