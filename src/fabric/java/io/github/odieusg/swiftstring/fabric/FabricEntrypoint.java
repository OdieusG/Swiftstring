package io.github.odieusg.swiftstring.fabric;

import com.mojang.logging.LogUtils;
import io.github.odieusg.swiftstring.SwiftstringCommands;
import io.github.odieusg.swiftstring.SwiftstringCommon;
import io.github.odieusg.swiftstring.core.ConfigManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;

public final class FabricEntrypoint implements ModInitializer {
    @Override
    public void onInitialize() {
        ConfigManager config = SwiftstringCommon.init(FabricLoader.getInstance().getConfigDir(), "Fabric",
                LogUtils.getLogger()::info, LogUtils.getLogger()::error);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                SwiftstringCommands.register(dispatcher, config, LogUtils.getLogger()::info));
    }
}
