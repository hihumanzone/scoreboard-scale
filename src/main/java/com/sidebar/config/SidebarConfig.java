package com.sidebar.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persists and caches sidebar customization settings for zero-allocation per-frame reads.
 */
public final class SidebarConfig {
    public static final int MIN_SCALE = 50;
    public static final int MAX_SCALE = 150;
    public static final int DEFAULT_SCALE = 100;
    public static final boolean DEFAULT_HIDE_SCORE_NUMBERS = false;

    private static final Logger LOGGER = LoggerFactory.getLogger("Scoreboard Scale");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE_NAME = "scoreboard-scale.json";

    private static volatile int scalePercent = DEFAULT_SCALE;
    private static volatile float scaleFactor = 1.0f;
    private static volatile boolean hideScoreNumbers = DEFAULT_HIDE_SCORE_NUMBERS;

    private SidebarConfig() {
    }

    public static int scalePercent() {
        return scalePercent;
    }

    public static float scaleFactor() {
        return scaleFactor;
    }

    public static boolean isDefaultScale() {
        return scalePercent == DEFAULT_SCALE;
    }

    public static boolean hideScoreNumbers() {
        return hideScoreNumbers;
    }

    public static void setScalePercent(int value) {
        int clamped = clampScale(value);
        scalePercent = clamped;
        scaleFactor = clamped / 100.0f;
    }

    public static void setHideScoreNumbers(boolean value) {
        hideScoreNumbers = value;
    }

    public static int clampScale(int value) {
        return Math.clamp(value, MIN_SCALE, MAX_SCALE);
    }

    public static void load() {
        loadFrom(defaultConfigPath());
    }

    public static void save() {
        saveTo(defaultConfigPath());
    }

    static void loadFrom(Path path) {
        if (!Files.exists(path)) {
            resetToDefaults();
            saveTo(path);
            return;
        }

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);
            if (data == null) {
                resetToDefaults();
                return;
            }
            setScalePercent(data.scalePercent);
            setHideScoreNumbers(data.hideScoreNumbers);
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Failed to read Scoreboard Scale config from {}, using defaults", path, e);
            resetToDefaults();
        }
    }

    static void saveTo(Path path) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            ConfigData data = new ConfigData(scalePercent, hideScoreNumbers);
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to save Sidebar config to {}", path, e);
        }
    }

    static void resetToDefaults() {
        setScalePercent(DEFAULT_SCALE);
        setHideScoreNumbers(DEFAULT_HIDE_SCORE_NUMBERS);
    }

    private static Path defaultConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE_NAME);
    }

    private static final class ConfigData {
        int scalePercent = DEFAULT_SCALE;
        boolean hideScoreNumbers = DEFAULT_HIDE_SCORE_NUMBERS;

        @SuppressWarnings("unused")
        ConfigData() {
        }

        ConfigData(int scalePercent, boolean hideScoreNumbers) {
            this.scalePercent = scalePercent;
            this.hideScoreNumbers = hideScoreNumbers;
        }
    }
}
