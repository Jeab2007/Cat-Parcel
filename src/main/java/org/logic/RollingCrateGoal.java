package org.logic;

/** Completes a level when a rolling crate is delivered. Other crates can serve as obstacles or brakes. */
public final class RollingCrateGoal implements LevelGoal {
    @Override
    public boolean isComplete(Board board) {
        return board.crates().stream().anyMatch(crate ->
                crate instanceof RollingCrate && board.isDelivered(crate));
    }
}
