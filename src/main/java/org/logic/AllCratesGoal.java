package org.logic;

/** Completes a level when every crate is parked on a compatible delivery pad. */
public final class AllCratesGoal implements LevelGoal {
    @Override
    public boolean isComplete(Board board) {
        return board.crates().stream().allMatch(board::isDelivered);
    }
}
