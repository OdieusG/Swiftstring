package io.github.odieusg.swiftstring.forge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.swiftstring.SwiftstringCommon;
import io.github.odieusg.swiftstring.core.ConfigManager;
import net.minecraftforge.fml.loading.FMLPaths;

/** Start-up shared by every Forge version; the per-version entrypoint adds the event listeners. */
final class ForgeCommon {
    private ForgeCommon() {
    }

    static ConfigManager init() {
        return SwiftstringCommon.init(FMLPaths.CONFIGDIR.get(), "Forge", LogUtils.getLogger()::info, LogUtils.getLogger()::error);
    }
}
