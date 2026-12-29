package io.github.odieusg.swiftstring;

import com.mojang.logging.LogUtils;
import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.Swiftstring;
import net.minecraft.server.MinecraftServer;

import java.nio.file.Path;

/** Start-up and change handling shared by Fabric, NeoForge and Forge. */
public final class SwiftstringEvents {
    private SwiftstringEvents() {
    }

    public static ConfigManager start(String loader, String minecraftVersion, Path configDirectory) {
        LogUtils.getLogger().info(Swiftstring.loadMessage(loader, minecraftVersion));
        ConfigManager config = new ConfigManager(configDirectory.resolve(Swiftstring.MOD_ID + ".toml"));
        String configError = config.loadOrCreate();
        if (configError != null) {
            LogUtils.getLogger().error(Swiftstring.MOD_NAME
                    + " config could not be loaded, using defaults until it is fixed and reloaded: {}", configError);
        }
        SwiftstringRuntime.init(config);
        LogUtils.getLogger().info(SwiftstringCommands.statusLine(config));
        return config;
    }

    /** Called after /swiftstring set or reload. */
    public static void settingsChanged(MinecraftServer server) {
        SwiftstringSync.sendToAll(server);
    }
}
