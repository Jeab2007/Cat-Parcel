package org;

import javafx.application.Application;
import org.ui.CatParcelApp;

/** Entry point that launches the JavaFX application. */
public class Main {
    /**
     * Launches Cat Parcel.
     *
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        Application.launch(CatParcelApp.class, args);
    }
}
