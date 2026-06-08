package com.saveyourtokens.config;

import com.google.gson.Gson;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AppConfigPersistence {

    private static final Path CONFIG_PATH = Path.of(
            System.getProperty("user.home"), ".saveyourtokens", "config.json");

    private AppConfigPersistence() {}

    /** Returns persisted config, or a fresh default config if none exists or parsing fails. */
    public static AppConfig load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                String json = Files.readString(CONFIG_PATH);
                AppConfig loaded = new Gson().fromJson(json, AppConfig.class);
                if (loaded != null) return loaded;
            }
        } catch (Exception ignored) {
            // Fall through to default
        }
        return new AppConfig();
    }

    /** Persists {@code config} to disk. Failures are silently swallowed to avoid crashing the UI. */
    public static void save(AppConfig config) {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, new Gson().toJson(config));
        } catch (IOException ignored) {
        }
    }
}
