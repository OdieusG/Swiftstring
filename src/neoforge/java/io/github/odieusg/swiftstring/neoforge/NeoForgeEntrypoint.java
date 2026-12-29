package io.github.odieusg.swiftstring.neoforge;

import com.mojang.logging.LogUtils;
import io.github.odieusg.swiftstring.BuildInfo;
import io.github.odieusg.swiftstring.SwiftstringCommands;
import io.github.odieusg.swiftstring.SwiftstringEvents;
import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.Swiftstring;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(Swiftstring.MOD_ID)
public final class NeoForgeEntrypoint {
    public NeoForgeEntrypoint(IEventBus modBus) {
        ConfigManager config = SwiftstringEvents.start("NeoForge", BuildInfo.MINECRAFT_VERSION, FMLPaths.CONFIGDIR.get());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                SwiftstringCommands.register(event.getDispatcher(), config, LogUtils.getLogger()::info));
    }
}
