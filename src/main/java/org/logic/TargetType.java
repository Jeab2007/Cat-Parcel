package org.logic;

/** The kinds of parcels a delivery pad accepts. */
public enum TargetType {
    NONE, ANY, CARDBOARD, ROLLING;

    static TargetType fromTile(char tile) {
        return switch (tile) {
            case '.' -> ANY;
            case 'c' -> CARDBOARD;
            case 'r' -> ROLLING;
            default -> NONE;
        };
    }

    boolean accepts(Crate crate) {
        return switch (this) {
            case NONE -> false;
            case ANY -> true;
            case CARDBOARD -> crate instanceof CardboardCrate;
            case ROLLING -> crate instanceof RollingCrate;
        };
    }
}
