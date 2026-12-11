package org.example.logic;

/** Column and row, counted from the top left. */
public record Position(int x, int y) {
    public Position step(Direction direction) {
        return new Position(x + direction.dx, y + direction.dy);
    }
}
