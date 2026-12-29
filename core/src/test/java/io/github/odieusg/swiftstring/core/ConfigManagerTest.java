package io.github.odieusg.swiftstring.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigManagerTest {
    @TempDir
    Path dir;

    @Test
    void writesDefaults() throws Exception {
        Path file = dir.resolve("swiftstring.toml");
        ConfigManager config = new ConfigManager(file);
        assertNull(config.loadOrCreate());
        String text = Files.readString(file);
        assertTrue(text.contains("[swiftstring]"));
        assertTrue(text.contains("bow_draw_ticks = 10"));
        Settings settings = new Settings(config);
        assertEquals(10, settings.bowDrawTicks());
        assertEquals(12, settings.crossbowChargeTicks());
        assertTrue(settings.bowEnabled());
    }

    @Test
    void setValidatesAndSaves() throws Exception {
        Path file = dir.resolve("swiftstring.toml");
        ConfigManager config = new ConfigManager(file);
        config.loadOrCreate();
        config.set("swiftstring.bow_draw_ticks", "5");
        assertThrows(ConfigException.class, () -> config.set("swiftstring.bow_draw_ticks", "0"));
        assertThrows(ConfigException.class, () -> config.set("swiftstring.enabled", "yes"));
        ConfigManager reloaded = new ConfigManager(file);
        reloaded.loadOrCreate();
        assertEquals(5, new Settings(reloaded).bowDrawTicks());
    }

    @Test
    void enabledFalseTurnsBothOff() throws Exception {
        ConfigManager config = new ConfigManager(dir.resolve("swiftstring.toml"));
        config.loadOrCreate();
        config.set("swiftstring.enabled", "false");
        Settings settings = new Settings(config);
        assertEquals(false, settings.bowEnabled());
        assertEquals(false, settings.crossbowEnabled());
    }
}
