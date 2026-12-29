package io.github.odieusg.swiftstring.draw;

import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.Settings;

/** Holds the loaded config for the mixins, which have no other way to reach it. */
public final class SwiftstringRuntime {
    private static volatile ConfigManager config;
    private static volatile Settings settings;

    private SwiftstringRuntime() {
    }

    public static void init(ConfigManager loadedConfig) {
        config = loadedConfig;
        settings = new Settings(loadedConfig);
    }

    /** The settings, or null before the mod has started (nothing changes then). */
    public static Settings settings() {
        return settings;
    }

    public static ConfigManager config() {
        return config;
    }
}
