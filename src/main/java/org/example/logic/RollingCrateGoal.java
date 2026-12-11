package org.example.logic;

public final class RollingCrateGoal implements LevelGoal {
    @Override
    public boolean isComplete(Board board) {
        return board.crates().stream().anyMatch(crate ->
                crate instanceof RollingCrate && board.isTarget(crate.position()));
    }
}
