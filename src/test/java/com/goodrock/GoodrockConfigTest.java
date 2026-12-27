package com.goodrock;

import com.goodrock.config.GoodrockConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoodrockConfigTest {
    @Test
    void createsDefaultConfigWhenMissing(@TempDir Path tempDir) throws IOException {
        Path cfgPath = tempDir.resolve("goodrock.json");
        GoodrockConfig loaded = GoodrockConfig.loadFrom(cfgPath);

        assertEquals(0.30, loaded.replaceChance, 1e-9);
        assertTrue(Files.exists(cfgPath));
        String raw = Files.readString(cfgPath, StandardCharsets.UTF_8);
        assertTrue(raw.contains("0.3"));
    }

    @Test
    void readsCustomChanceFromExistingConfig(@TempDir Path tempDir) throws IOException {
        Path cfgPath = tempDir.resolve("goodrock.json");
        Files.writeString(cfgPath, "{\"replaceChance\": 0.10}\n", StandardCharsets.UTF_8);

        GoodrockConfig loaded = GoodrockConfig.loadFrom(cfgPath);
        assertEquals(0.10, loaded.replaceChance, 1e-9);
    }

    @Test
    void clampsOutOfRangeAndInvalidValues(@TempDir Path tempDir) throws IOException {
        Path lowPath = tempDir.resolve("low.json");
        Files.writeString(lowPath, "{\"replaceChance\": -0.5}\n", StandardCharsets.UTF_8);
        assertEquals(0.0, GoodrockConfig.loadFrom(lowPath).replaceChance, 1e-9);

        Path highPath = tempDir.resolve("high.json");
        Files.writeString(highPath, "{\"replaceChance\": 2.5}\n", StandardCharsets.UTF_8);
        assertEquals(1.0, GoodrockConfig.loadFrom(highPath).replaceChance, 1e-9);

        assertEquals(0.30, GoodrockConfig.clampChance(Double.NaN), 1e-9);
        assertEquals(0.30, GoodrockConfig.clampChance(Double.POSITIVE_INFINITY), 1e-9);
    }

    @Test
    void fallsBackToDefaultOnMalformedJson(@TempDir Path tempDir) throws IOException {
        Path badPath = tempDir.resolve("bad.json");
        Files.writeString(badPath, "{not-valid-json", StandardCharsets.UTF_8);

        GoodrockConfig loaded = GoodrockConfig.loadFrom(badPath);
        assertEquals(0.30, loaded.replaceChance, 1e-9);
    }
}
