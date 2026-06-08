package com.saveyourtokens.app;

/**
 * Application entry point. Kept separate from SaveYourTokensApp so the fat JAR
 * launcher class does not extend Application, which is required by the JavaFX
 * module system when running from a shaded JAR without explicit module configuration.
 */
public class Main {
    public static void main(String[] args) {
        SaveYourTokensApp.launch(SaveYourTokensApp.class, args);
    }
}
