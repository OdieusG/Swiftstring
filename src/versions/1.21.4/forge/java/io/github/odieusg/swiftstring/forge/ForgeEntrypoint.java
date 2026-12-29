package io.github.odieusg.swiftstring.forge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.swiftstring.SwiftstringCommands;
import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.Swiftstring;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge entrypoint for Forge's older event bus (Minecraft 1.21.5 and earlier). */
@Mod(Swiftstring.MOD_ID)
public final class ForgeEntrypoint {
    public ForgeEntrypoint() {
        ConfigManager config = ForgeCommon.init();
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                SwiftstringCommands.register(event.getDispatcher(), config, LogUtils.getLogger()::info));
    }
}
