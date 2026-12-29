package io.github.odieusg.swiftstring.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigManagerTest {
    @TempDir
    Path directory;

    @Test
    void writesDefaultsWhenTheFileIsMissing() throws Exception {
        Path file = directory.resolve("swiftstring.toml");
        ConfigManager config = new ConfigManager(file);

        assertNull(config.loadOrCreate());

        String contents = Files.readString(file);
        assertTrue(contents.startsWith("[swiftstring]\n"));
        assertTrue(contents.contains("enabled = true"));
        assertTrue(contents.contains("bow_draw_ticks = 10"));
        assertTrue(contents.contains("crossbow_charge_ticks = 12"));
        assertTrue(contents.contains("sync_to_clients = true"));
        assertTrue(contents.contains("crossbow_pull_for_everyone = true"));
        assertTrue(contents.contains("affect_mobs = false"));
        assertTrue(contents.contains("crossbow_hold_to_fire = false"));
    }

    @Test
    void readsAFileSavedWithABom() throws Exception {
        Path file = directory.resolve("swiftstring.toml");
        Files.writeString(file, "\uFEFF[swiftstring]\nbow_draw_ticks = 7\n");
        ConfigManager config = new ConfigManager(file);

        assertNull(config.loadOrCreate());
        assertEquals(7L, config.get("swiftstring.bow_draw_ticks"));
        // Missing keys get their defaults and are written back.
        assertEquals(12L, config.get("swiftstring.crossbow_charge_ticks"));
        assertTrue(Files.readString(file).contains("crossbow_charge_ticks = 12"));
    }

    @Test
    void keepsDefaultsAndTheFileWhenTheFileIsBroken() throws Exception {
        Path file = directory.resolve("swiftstring.toml");
        String broken = "[swiftstring]\nbow_draw_ticks = = 7\n";
        Files.writeString(file, broken);
        ConfigManager config = new ConfigManager(file);

        assertNotNull(config.loadOrCreate());
        assertEquals(10L, config.get("swiftstring.bow_draw_ticks"));
        assertEquals(broken, Files.readString(file));
        assertThrows(ConfigException.class, () -> config.set("swiftstring.bow_draw_ticks", "5"));
    }

    @Test
    void setWritesTheFileAndReloadReadsIt() throws Exception {
        Path file = directory.resolve("swiftstring.toml");
        ConfigManager config = new ConfigManager(file);
        config.loadOrCreate();

        assertEquals(false, config.set("swiftstring.enabled", "false"));
        assertEquals(4L, config.set("swiftstring.crossbow_charge_ticks", "4"));
        assertTrue(Files.readString(file).contains("crossbow_charge_ticks = 4"));

        Files.writeString(file, Files.readString(file).replace("bow_draw_ticks = 10", "bow_draw_ticks = 15"));
        assertEquals(1, config.reload());
        assertEquals(15L, config.get("swiftstring.bow_draw_ticks"));
        assertFalse(new SwiftSettings(config).enabled());
        assertEquals(DrawTimes.VANILLA, new SwiftSettings(config).drawTimes());
    }

    @Test
    void aBadReloadKeepsTheCurrentValues() throws Exception {
        Path file = directory.resolve("swiftstring.toml");
        ConfigManager config = new ConfigManager(file);
        config.loadOrCreate();
        config.set("swiftstring.bow_draw_ticks", "8");
        Files.writeString(file, "[swiftstring]\nbow_draw_ticks = 0\n");

        assertThrows(ConfigException.class, config::reload);
        assertEquals(8L, config.get("swiftstring.bow_draw_ticks"));
    }

    @ParameterizedTest
    @CsvSource({
            "swiftstring.enabled, 1",
            "swiftstring.enabled, yes",
            "swiftstring.bow_draw_ticks, 0",
            "swiftstring.bow_draw_ticks, 201",
            "swiftstring.bow_draw_ticks, 1.5",
            "swiftstring.crossbow_charge_ticks, 0",
            "swiftstring.crossbow_charge_ticks, -3",
            "swiftstring.sync_to_clients, on",
            "swiftstring.unknown, true"
    })
    void rejectsBadValues(String key, String value) throws Exception {
        ConfigManager config = new ConfigManager(directory.resolve("swiftstring.toml"));
        config.loadOrCreate();
        assertThrows(ConfigException.class, () -> config.set(key, value));
    }
}
