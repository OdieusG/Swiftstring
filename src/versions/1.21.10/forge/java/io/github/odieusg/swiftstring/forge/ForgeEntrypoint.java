package io.github.odieusg.swiftstring.forge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.swiftstring.SwiftstringCommands;
import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.Swiftstring;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge entrypoint for Forge's newer event bus (Minecraft 1.21.6 and later). */
@Mod(Swiftstring.MOD_ID)
public final class ForgeEntrypoint {
    public ForgeEntrypoint() {
        ConfigManager config = ForgeCommon.init();
        RegisterCommandsEvent.BUS.addListener(event ->
                SwiftstringCommands.register(event.getDispatcher(), config, LogUtils.getLogger()::info));
    }
}
