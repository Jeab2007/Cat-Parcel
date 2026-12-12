package org.logic;

/** Different delivery contracts use the same completion check. */
public interface LevelGoal {
    /**
     * Checks whether the board satisfies this level objective.
     *
     * @param board the current board
     * @return whether the objective is complete
     */
    boolean isComplete(Board board);
}
