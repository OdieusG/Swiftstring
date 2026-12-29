package io.github.odieusg.swiftstring;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.odieusg.swiftstring.compat.Compat;
import io.github.odieusg.swiftstring.core.ConfigException;
import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.Swiftstring;
import io.github.odieusg.swiftstring.draw.DrawEnchantments;
import java.io.IOException;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/** /swiftstring set &lt;key&gt; &lt;value&gt;, /swiftstring reload and /swiftstring status, operators only. */
public final class SwiftstringCommands {
    private SwiftstringCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, ConfigManager config, Consumer<String> logger) {
        LiteralArgumentBuilder<CommandSourceStack> setCommand = Commands.literal("set");
        for (String key : ConfigManager.keys()) {
            setCommand.then(Commands.literal(key)
                    .then(Commands.argument("value", Compat.greedyString())
                            .executes(context -> set(context.getSource(), config, logger, key,
                                    context.getArgument("value", String.class)))));
        }
        dispatcher.register(Commands.literal(Swiftstring.MOD_ID)
                .requires(Compat.operatorRequirement())
                .executes(context -> status(context.getSource(), config))
                .then(setCommand)
                .then(Commands.literal("reload").executes(context -> reload(context.getSource(), config)))
                .then(Commands.literal("status").executes(context -> status(context.getSource(), config))));
    }

    private static int set(CommandSourceStack source, ConfigManager config, Consumer<String> logger, String key, String value) {
        if (!Compat.isOperator(source)) {
            source.sendFailure(Component.literal("You do not have permission to use this command."));
            return 0;
        }
        try {
            String shown = ConfigManager.displayValue(config.set(key, value));
            logger.accept(Swiftstring.MOD_NAME + " config: " + key + " = " + shown);
            source.sendSuccess(() -> Component.literal(key + " = " + shown), false);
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
            return 1;
        } catch (ConfigException | IOException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        }
    }

    private static int status(CommandSourceStack source, ConfigManager config) {
        StringBuilder text = new StringBuilder(Swiftstring.MOD_NAME + " settings:");
        for (String key : ConfigManager.keys()) {
            text.append("\n  ").append(key).append(" = ").append(ConfigManager.displayValue(config.get(key)));
        }
        boolean loaded = DrawEnchantments.available(source.getServer());
        text.append("\n  draw enchantments loaded: ").append(loaded ? "yes" : "no (crossbows charge faster on the server only)");
        if (config.loadError() != null) {
            text.append("\n  config error: ").append(config.loadError());
        }
        String message = text.toString();
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }
}
