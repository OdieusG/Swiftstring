package io.github.odieusg.swiftstring.fabric;

import com.mojang.logging.LogUtils;
import io.github.odieusg.swiftstring.BuildInfo;
import io.github.odieusg.swiftstring.SwiftstringCommands;
import io.github.odieusg.swiftstring.SwiftstringEvents;
import io.github.odieusg.swiftstring.core.ConfigManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;

public final class FabricEntrypoint implements ModInitializer {
    @Override
    public void onInitialize() {
        ConfigManager config = SwiftstringEvents.start("Fabric", BuildInfo.MINECRAFT_VERSION,
                FabricLoader.getInstance().getConfigDir());
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                SwiftstringCommands.register(dispatcher, config, LogUtils.getLogger()::info));
    }
}
