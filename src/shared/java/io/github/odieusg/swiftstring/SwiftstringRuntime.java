package io.github.odieusg.swiftstring;

import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.DrawTimes;
import io.github.odieusg.swiftstring.core.SwiftSettings;

/**
 * Where the running game finds Swiftstring's settings. The server side reads the config; the
 * client side holds whatever the server it is connected to sent (vanilla until it sends any).
 */
public final class SwiftstringRuntime {
    private static ConfigManager config;
    private static SwiftSettings settings;
    private static volatile DrawTimes clientTimes = DrawTimes.VANILLA;

    private SwiftstringRuntime() {
    }

    public static void init(ConfigManager configManager) {
        config = configManager;
        settings = new SwiftSettings(configManager);
    }

    public static ConfigManager config() {
        return config;
    }

    /** Server-side settings; null until the mod has started (for example on a client before any world). */
    public static SwiftSettings settings() {
        return settings;
    }

    /** The draw times the server applies right now. */
    public static DrawTimes serverTimes() {
        return settings == null ? DrawTimes.VANILLA : settings.drawTimes();
    }

    /** The draw times this client was told by its server. */
    public static DrawTimes clientTimes() {
        return clientTimes;
    }

    public static void setClientTimes(DrawTimes times) {
        clientTimes = times == null ? DrawTimes.VANILLA : times;
    }

    /** Server times for server-side code, client times for client-side code. */
    public static DrawTimes times(boolean clientSide) {
        return clientSide ? clientTimes : serverTimes();
    }
}
