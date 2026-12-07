package com.sidebar.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SidebarConfigTest {
    @TempDir
    Path tempDir;

    @BeforeEach
    void resetDefaults() {
        SidebarConfig.resetToDefaults();
    }

    @Test
    void defaultsAreExpected() {
        assertEquals(100, SidebarConfig.scalePercent());
        assertEquals(1.0f, SidebarConfig.scaleFactor(), 1e-6f);
        assertTrue(SidebarConfig.isDefaultScale());
        assertFalse(SidebarConfig.hideScoreNumbers());
    }

    @Test
    void scaleIsClampedToAllowedBounds() {
        SidebarConfig.setScalePercent(10);
        assertEquals(50, SidebarConfig.scalePercent());
        assertEquals(0.5f, SidebarConfig.scaleFactor(), 1e-6f);
        assertFalse(SidebarConfig.isDefaultScale());

        SidebarConfig.setScalePercent(250);
        assertEquals(150, SidebarConfig.scalePercent());
        assertEquals(1.5f, SidebarConfig.scaleFactor(), 1e-6f);

        SidebarConfig.setScalePercent(100);
        assertTrue(SidebarConfig.isDefaultScale());
    }

    @Test
    void saveAndLoadRoundTripPersistsValues() {
        Path configFile = this.tempDir.resolve("sidebar.json");
        SidebarConfig.setScalePercent(75);
        SidebarConfig.setHideScoreNumbers(true);
        SidebarConfig.saveTo(configFile);

        SidebarConfig.resetToDefaults();
        SidebarConfig.loadFrom(configFile);

        assertEquals(75, SidebarConfig.scalePercent());
        assertEquals(0.75f, SidebarConfig.scaleFactor(), 1e-6f);
        assertTrue(SidebarConfig.hideScoreNumbers());
    }

    @Test
    void missingOrMalformedConfigFallsBackToDefaults() throws IOException {
        Path missingFile = this.tempDir.resolve("missing.json");
        SidebarConfig.setScalePercent(120);
        SidebarConfig.setHideScoreNumbers(true);
        SidebarConfig.loadFrom(missingFile);

        assertTrue(Files.exists(missingFile));
        assertEquals(100, SidebarConfig.scalePercent());
        assertFalse(SidebarConfig.hideScoreNumbers());

        Path corruptFile = this.tempDir.resolve("corrupt.json");
        Files.writeString(corruptFile, "{ not valid json");
        SidebarConfig.setScalePercent(130);
        SidebarConfig.setHideScoreNumbers(true);
        SidebarConfig.loadFrom(corruptFile);

        assertEquals(100, SidebarConfig.scalePercent());
        assertFalse(SidebarConfig.hideScoreNumbers());
    }

    @Test
    void outOfRangeFileValueIsClampedOnLoad() throws IOException {
        Path file = this.tempDir.resolve("clamped.json");
        Files.writeString(file, "{\"scalePercent\": 500, \"hideScoreNumbers\": true}");
        SidebarConfig.loadFrom(file);

        assertEquals(150, SidebarConfig.scalePercent());
        assertEquals(1.5f, SidebarConfig.scaleFactor(), 1e-6f);
        assertTrue(SidebarConfig.hideScoreNumbers());
    }
}
