package org.logic;

/** Four movement directions expressed as offsets in a grid whose origin is at the top left. */
public enum Direction {
    /** One row toward the top of the board. */
    UP(0, -1),
    /** One row toward the bottom of the board. */
    DOWN(0, 1),
    /** One column to the left. */
    LEFT(-1, 0),
    /** One column to the right. */
    RIGHT(1, 0);

    /** Change in column. */
    final int dx;
    /** Change in row. */
    final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }
}
