package io.github.odieusg.swiftstring;

import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.Swiftstring;
import io.github.odieusg.swiftstring.draw.SwiftstringRuntime;
import java.nio.file.Path;
import java.util.function.Consumer;

/** Start-up shared by Fabric, NeoForge and Forge. */
public final class SwiftstringCommon {
    private SwiftstringCommon() {
    }

    public static ConfigManager init(Path configDirectory, String loader, Consumer<String> info, Consumer<String> error) {
        info.accept(Swiftstring.loadMessage(loader, BuildInfo.MINECRAFT_VERSION));
        ConfigManager config = new ConfigManager(configDirectory.resolve(Swiftstring.MOD_ID + ".toml"));
        String configError = config.loadOrCreate();
        if (configError != null) {
            error.accept(Swiftstring.MOD_NAME + " config could not be loaded, using defaults until it is fixed and reloaded: "
                    + configError);
        }
        SwiftstringRuntime.init(config);
        return config;
    }
}
