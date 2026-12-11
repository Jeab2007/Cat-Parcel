package org.logic;

public final class AllCratesGoal implements LevelGoal {
    @Override
    public boolean isComplete(Board board) {
        return board.crates().stream().allMatch(board::isDelivered);
    }
}
