package io.github.odieusg.swiftstring;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.odieusg.swiftstring.compat.Compat;
import io.github.odieusg.swiftstring.core.ConfigException;
import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.SwiftSettings;
import io.github.odieusg.swiftstring.core.Swiftstring;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * /swiftstring and /swiftstring status show whether Swiftstring is on, for everyone (single
 * player without cheats too); operators also see every setting. /swiftstring set &lt;key&gt; &lt;value&gt;
 * and /swiftstring reload are for operators only.
 */
public final class SwiftstringCommands {
    private SwiftstringCommands() {
    }

    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher,
            ConfigManager config,
            Consumer<String> logger
    ) {
        LiteralArgumentBuilder<CommandSourceStack> setCommand = Commands.literal("set")
                .requires(Compat.operatorRequirement());
        for (String key : ConfigManager.keys()) {
            setCommand.then(Commands.literal(key)
                    .then(Commands.argument("value", Compat.greedyString())
                            .executes(context -> set(
                                    context.getSource(),
                                    config,
                                    logger,
                                    key,
                                    context.getArgument("value", String.class)
                            ))));
        }
        dispatcher.register(Commands.literal(Swiftstring.MOD_ID)
                .executes(context -> show(context.getSource(), config))
                .then(Commands.literal("status")
                        .executes(context -> status(context.getSource(), config)))
                .then(setCommand)
                .then(Commands.literal("reload")
                        .requires(Compat.operatorRequirement())
                        .executes(context -> reload(context.getSource(), config))));
    }

    /** Status for everyone, plus every setting for operators. */
    private static int show(CommandSourceStack source, ConfigManager config) {
        if (!Compat.isOperator(source)) {
            return status(source, config);
        }
        StringBuilder text = new StringBuilder(statusLine(config)).append('\n')
                .append(Swiftstring.MOD_NAME).append(" settings:");
        for (String key : ConfigManager.keys()) {
            text.append('\n').append(key).append(" = ").append(ConfigManager.displayValue(config.get(key)));
        }
        source.sendSuccess(() -> Component.literal(text.toString()), false);
        return 1;
    }

    private static int status(CommandSourceStack source, ConfigManager config) {
        source.sendSuccess(() -> Component.literal(statusLine(config)), false);
        return 1;
    }

    public static String statusLine(ConfigManager config) {
        return new SwiftSettings(config).statusLine(config.loadError());
    }

    private static int set(
            CommandSourceStack source,
            ConfigManager config,
            Consumer<String> logger,
            String key,
            String value
    ) {
        if (!Compat.isOperator(source)) {
            source.sendFailure(Component.literal("You do not have permission to use this command."));
            return 0;
        }
        try {
            Object newValue = config.set(key, value);
            String displayedValue = ConfigManager.displayValue(newValue);
            logger.accept(Swiftstring.MOD_NAME + " config: " + key + " = " + displayedValue);
            source.sendSuccess(() -> Component.literal(key + " = " + displayedValue), false);
            changed(source.getServer());
            return 1;
        } catch (ConfigException | IOException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        }
    }

    private static int reload(CommandSourceStack source, ConfigManager config) {
        if (!Compat.isOperator(source)) {
            source.sendFailure(Component.literal("You do not have permission to use this command."));
            return 0;
        }
        try {
            int changed = config.reload();
            source.sendSuccess(() -> Component.literal("Reloaded " + Swiftstring.MOD_NAME + " config; "
                    + changed + " values changed."), false);
            changed(source.getServer());
            return 1;
        } catch (ConfigException | IOException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        }
    }

    /** Hook for anything that must follow a settings change. */
    private static void changed(MinecraftServer server) {
        SwiftstringEvents.settingsChanged(server);
    }
}
