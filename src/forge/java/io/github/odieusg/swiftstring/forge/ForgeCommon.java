package io.github.odieusg.swiftstring.forge;

import io.github.odieusg.swiftstring.BuildInfo;
import io.github.odieusg.swiftstring.SwiftstringEvents;
import io.github.odieusg.swiftstring.core.ConfigManager;
import net.minecraftforge.fml.loading.FMLPaths;

/** Start-up shared by every Forge version; the per-version entrypoint adds the event listeners. */
final class ForgeCommon {
    private ForgeCommon() {
    }

    static ConfigManager init() {
        return SwiftstringEvents.start("Forge", BuildInfo.MINECRAFT_VERSION, FMLPaths.CONFIGDIR.get());
    }
}
