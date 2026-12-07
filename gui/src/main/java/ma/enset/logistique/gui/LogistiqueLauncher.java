package ma.enset.logistique.gui;

import javafx.application.Application;

import java.util.Arrays;

/**
 * Lanceur JavaFX utilisable depuis le classpath, sans module JavaFX explicite.
 */
public final class LogistiqueLauncher {

    private LogistiqueLauncher() {
    }

    public static void main(String[] args) {
        Application.launch(LogistiqueApp.class, args);
        if (Arrays.asList(args).contains("--smoke") && !LogistiqueApp.smokeReussi()) {
            System.exit(1);
        }
    }
}
