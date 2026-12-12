package org.logic;

/** The kinds of parcels a delivery pad accepts. */
public enum TargetType {
    /** A cell without a delivery pad. */
    NONE,
    /** A star pad that accepts any parcel. */
    ANY,
    /** A box pad that accepts a cardboard crate. */
    CARDBOARD,
    /** A wheel pad that accepts a rolling crate. */
    ROLLING;

    /**
     * Decodes the map character for a delivery pad.
     *
     * @param tile a character from the level layout
     * @return the pad type represented by the tile
     */
    static TargetType fromTile(char tile) {
        return switch (tile) {
            case '.' -> ANY;
            case 'c' -> CARDBOARD;
            case 'r' -> ROLLING;
            default -> NONE;
        };
    }

    /**
     * Checks which kind of parcel a pad accepts.
     *
     * @param crate a parcel occupying the cell
     * @return whether the parcel matches this pad type
     */
    boolean accepts(Crate crate) {
        return switch (this) {
            case NONE -> false;
            case ANY -> true;
            case CARDBOARD -> crate instanceof CardboardCrate;
            case ROLLING -> crate instanceof RollingCrate;
        };
    }
}
