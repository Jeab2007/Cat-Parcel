package org.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Stores the number of consecutive deliveries the player has completed. */
final class CampaignProgress {
    private final Path file;
    private final int total;
    private int completed;

    /**
     * Loads the number of consecutive completed levels from disk.
     *
     * @param file the file that stores campaign progress
     * @param total the total number of levels
     */
    CampaignProgress(Path file, int total) {
        this.file = file;
        this.total = total;
        try {
            int saved = Integer.parseInt(Files.readString(file).strip());
            completed = Math.max(0, Math.min(saved, total));
        } catch (IOException | NumberFormatException ignored) {
            completed = 0;
        }
    }

    /**
     * Returns the recorded progress for the current session.
     *
     * @return the number of consecutive completed levels
     */
    int completed() {
        return completed;
    }

    /**
     * Checks whether a campaign level is available to open.
     *
     * @param index the zero-based level index
     * @return whether the level is unlocked and in the campaign
     */
    boolean canPlay(int index) {
        return index >= 0 && index < total && index <= completed;
    }

    /**
     * Records newly completed progress and attempts to save it.
     *
     * @param index the zero-based index of the level just completed
     */
    void finish(int index) {
        if (!canPlay(index) || index < completed) return;
        completed = index + 1;
        try {
            Files.writeString(file, Integer.toString(completed));
        } catch (IOException e) {
            System.err.println("Could not save Cat Parcel progress: " + e.getMessage());
        }
    }
}
