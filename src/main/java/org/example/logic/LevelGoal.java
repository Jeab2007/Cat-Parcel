package org.example.logic;

/** Different delivery contracts use the same completion check. */
public interface LevelGoal {
    boolean isComplete(Board board);
}
