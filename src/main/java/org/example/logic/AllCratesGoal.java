package org.example.logic;

public final class AllCratesGoal implements LevelGoal {
    @Override
    public boolean isComplete(Board board) {
        return board.crates().stream().allMatch(crate -> board.isTarget(crate.position()));
    }
}
