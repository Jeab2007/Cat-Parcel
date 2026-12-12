package org.logic;

/**
 * Coordinates of a board cell, counted from the top left.
 *
 * @param x the zero-based column
 * @param y the zero-based row
 */
public record Position(int x, int y) {
    /**
     * Computes the adjacent coordinate in the given direction.
     *
     * @param direction the offset to apply
     * @return the new coordinates before collision checks
     */
    public Position step(Direction direction) {
        return new Position(x + direction.dx, y + direction.dy);
    }
}
