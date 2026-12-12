package org.logic;

/** Briefcase that moves exactly two cells when both cells are clear. */
public final class Briefcase extends Crate {
    /**
     * Creates the parcel at its starting cell.
     *
     * @param start the initial position
     */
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
