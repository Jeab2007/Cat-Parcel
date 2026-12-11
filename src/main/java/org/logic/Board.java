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

    public int width() { return level.rows().get(0).length(); }
    public int height() { return level.rows().size(); }
    public Position player() { return player; }
    public List<Crate> crates() { return List.copyOf(crates); }
    public int steps() { return history.size(); }
    public boolean isComplete() { return level.goal().isComplete(this); }

    private char tile(Position cell) {
        return level.rows().get(cell.y()).charAt(cell.x());
    }

    public boolean isWall(Position cell) {
        return cell.x() < 0 || cell.x() >= width() || cell.y() < 0 || cell.y() >= height()
                || tile(cell) == '#';
    }

    public boolean isTarget(Position cell) {
        return targetType(cell) != TargetType.NONE;
    }

    public TargetType targetType(Position cell) {
        return isWall(cell) ? TargetType.NONE : TargetType.fromTile(tile(cell));
    }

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

    public boolean isDelivered(Crate crate) {
        return targetType(crate.position()).accepts(crate);
    }

    public Crate crateAt(Position cell) {
        for (Crate crate : crates) {
            if (crate.position().equals(cell)) return crate;
        }
        return null;
    }

    public boolean isFree(Position cell) {
        return !isWall(cell) && crateAt(cell) == null;
    }

    /** Returns false for a blocked move. A rejected move never enters history. */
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

    public boolean undo() {
        if (history.isEmpty()) return false;
        Move last = history.pop();
        player = last.playerBefore();
        if (last.pushed() != null) last.pushed().moveTo(last.crateBefore());
        return true;
    }
}
