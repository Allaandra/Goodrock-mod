package com.goodrock.config;

import com.goodrock.GoodrockConstants;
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

public class GoodrockConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("goodrock");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static GoodrockConfig instance = new GoodrockConfig();

    public double replaceChance = GoodrockConstants.DEFAULT_REPLACE_CHANCE;

    public static GoodrockConfig get() {
        return instance;
    }

    public static void load() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("goodrock.json");
        instance = loadFrom(configPath);
    }

    public static GoodrockConfig loadFrom(Path configPath) {
        if (Files.exists(configPath)) {
            try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
                GoodrockConfig loaded = GSON.fromJson(reader, GoodrockConfig.class);
                if (loaded != null) {
                    loaded.replaceChance = clampChance(loaded.replaceChance);
                    return loaded;
                }
                LOGGER.warn("Config {} was empty; falling back to defaults.", configPath);
            } catch (IOException | JsonParseException e) {
                LOGGER.warn("Failed to read config {}; using defaults.", configPath, e);
            }
            return new GoodrockConfig();
        }

        GoodrockConfig created = new GoodrockConfig();
        save(configPath, created);
        return created;
    }

    public static double clampChance(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return GoodrockConstants.DEFAULT_REPLACE_CHANCE;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }

    private static void save(Path path, GoodrockConfig config) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to write default config to {}", path, e);
        }
    }
}
