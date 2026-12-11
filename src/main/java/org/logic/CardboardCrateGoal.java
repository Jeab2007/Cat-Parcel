package org.logic;

public final class CardboardCrateGoal implements LevelGoal {
    @Override
    public boolean isComplete(Board board) {
        return board.crates().stream().anyMatch(crate ->
                crate instanceof CardboardCrate && board.isDelivered(crate));
    }
}
