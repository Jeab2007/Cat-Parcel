package org.logic;

/** Completes a level when a cardboard crate is parked on a compatible delivery pad. */
public final class CardboardCrateGoal implements LevelGoal {
    @Override
    public boolean isComplete(Board board) {
        return board.crates().stream().anyMatch(crate ->
                crate instanceof CardboardCrate && board.isDelivered(crate));
    }
}
