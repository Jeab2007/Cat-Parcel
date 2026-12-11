package org.example.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Stores the number of consecutive deliveries the player has completed. */
final class CampaignProgress {
    private final Path file;
    private final int total;
    private int completed;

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

    int completed() {
        return completed;
    }

    boolean canPlay(int index) {
        return index >= 0 && index < total && index <= completed;
    }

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
