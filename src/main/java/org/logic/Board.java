package org.logic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.List;

/** Owns one level's mutable state. A history entry represents one legal step. */
public final class Board {
    private final Level level;
    private final List<Crate> crates = new ArrayList<>();
    private final Deque<Move> history = new ArrayDeque<>();
    private Position player;

    private record Move(Position playerBefore, Crate pushed, Position crateBefore) {}

    /**
     * Creates a fresh board by reading the starting positions in the level map.
     *
     * @param level layout and completion rule to use
     */
    public Board(Level level) {
        this.level = level;
        for (int y = 0; y < height(); y++) {
            for (int x = 0; x < width(); x++) {
                Position cell = new Position(x, y);
                switch (tile(cell)) {
                    case '@' -> player = cell;
                    case 'C' -> crates.add(new CardboardCrate(cell));
                    case 'R' -> crates.add(new RollingCrate(cell));
                    case 'B' -> crates.add(new Briefcase(cell));
                    case 'F' -> crates.add(new FruitCrate(cell));
                    case 'T' -> crates.add(new SparePartsCrate(cell));
                    case 'H' -> crates.add(new CargoCrate(cell));
                    case 'M' -> crates.add(new SealedCrate(cell));
                    default -> { }
                }
            }
        }
    }

    /**
     * Returns the number of columns.
     *
     * @return the board width in cells
     */
    public int width() { return level.rows().get(0).length(); }
    /**
     * Returns the number of rows.
     *
     * @return the board height in cells
     */
    public int height() { return level.rows().size(); }
    /**
     * Returns the cat position.
     *
     * @return the current player cell
     */
    public Position player() { return player; }
    /**
     * Returns a read-only snapshot of the parcel list.
     *
     * @return the crate objects in their original list order
     */
    public List<Crate> crates() { return List.copyOf(crates); }
    /**
     * Counts the successful steps currently in the undo history.
     *
     * @return the number of moves taken, excluding blocked or undone moves
     */
    public int steps() { return history.size(); }
    /**
     * Checks the goal chosen by the level.
     *
     * @return whether the board satisfies that goal
     */
    public boolean isComplete() { return level.goal().isComplete(this); }

    private char tile(Position cell) {
        return level.rows().get(cell.y()).charAt(cell.x());
    }

    /**
     * Checks whether a cell is blocked by the board boundary or a wall.
     *
     * @param cell the position to inspect
     * @return whether the cell is a wall or lies outside the board
     */
    public boolean isWall(Position cell) {
        return cell.x() < 0 || cell.x() >= width() || cell.y() < 0 || cell.y() >= height()
                || tile(cell) == '#';
    }

    /**
     * Checks whether a cell contains any delivery pad.
     *
     * @param cell the position to inspect
     * @return whether the cell contains a pad
     */
    public boolean isTarget(Position cell) {
        return targetType(cell) != TargetType.NONE;
    }

    /**
     * Reads the delivery pad at a cell.
     *
     * @param cell the position to inspect
     * @return the pad type or {@link TargetType#NONE}
     */
    public TargetType targetType(Position cell) {
        return isWall(cell) ? TargetType.NONE : TargetType.fromTile(tile(cell));
    }

    /**
     * Collects the pad types defined in the current level.
     *
     * @return a new set of pad types, excluding cells without pads
     */
    public EnumSet<TargetType> targetTypes() {
        EnumSet<TargetType> types = EnumSet.noneOf(TargetType.class);
        for (String row : level.rows()) {
            for (int x = 0; x < row.length(); x++) {
                types.add(TargetType.fromTile(row.charAt(x)));
            }
        }
        types.remove(TargetType.NONE);
        return types;
    }

    /**
     * Checks whether the crate is parked on a compatible pad.
     *
     * @param crate the parcel to check
     * @return whether its current pad accepts it
     */
    public boolean isDelivered(Crate crate) {
        return targetType(crate.position()).accepts(crate);
    }

    /**
     * Finds the parcel occupying a cell.
     *
     * @param cell the position to inspect
     * @return the crate at that position or {@code null}
     */
    public Crate crateAt(Position cell) {
        for (Crate crate : crates) {
            if (crate.position().equals(cell)) return crate;
        }
        return null;
    }

    /**
     * Checks whether a crate can move into a cell.
     *
     * @param cell the candidate position
     * @return whether the cell is within the board and clear of walls and crates
     */
    public boolean isFree(Position cell) {
        return !isWall(cell) && crateAt(cell) == null;
    }

    /**
     * Attempts one player step and pushes a crate when the path permits it.
     * Only a successful step records the old player and crate positions for undo.
     *
     * @param direction the requested movement direction
     * @return {@code true} if the board changed, or {@code false} if blocked or already complete
     */
    public boolean move(Direction direction) {
        if (isComplete()) return false;
        Position next = player.step(direction);
        if (isWall(next)) return false;

        Crate crate = crateAt(next);
        if (crate != null) {
            Position stop = crate.destination(this, direction);
            if (stop.equals(next)) return false;
            crate.moveTo(stop);
        }
        history.push(new Move(player, crate, next));
        player = next;
        return true;
    }

    /**
     * Restores the player and any pushed crate to their positions before the latest step.
     *
     * @return whether there was a step to undo
     */
    public boolean undo() {
        if (history.isEmpty()) return false;
        Move last = history.pop();
        player = last.playerBefore();
        if (last.pushed() != null) last.pushed().moveTo(last.crateBefore());
        return true;
    }
}
