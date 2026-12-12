package org.ui;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;

/** Loads and plays the push and delivery clips. */
final class GameSound {
    private final Clip push = load("push");
    private final Clip delivered = load("delivered");
    private boolean enabled = true;

    private Clip load(String name) {
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(
                getClass().getResource("/sound/" + name + ".wav"))) {
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            return clip;
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException e) {
            return null; // The board is still playable on machines without audio output.
        }
    }

    /** Toggles whether sound effects are enabled. */
    void toggle() { enabled = !enabled; }
    /**
     * Reads the current sound setting.
     *
     * @return whether sound effects are enabled
     */
    boolean enabled() { return enabled; }

    /**
     * Plays the push sound or the success sound if audio is available and enabled.
     *
     * @param completed whether the push completed the level
     */
    void playPush(boolean completed) {
        Clip clip = completed ? delivered : push;
        if (enabled && clip != null) {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }

    /** Releases any loaded audio clips. */
    void close() {
        if (push != null) push.close();
        if (delivered != null) delivered.close();
    }
}
