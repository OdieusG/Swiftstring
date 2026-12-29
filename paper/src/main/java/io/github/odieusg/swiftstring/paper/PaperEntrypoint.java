package io.github.odieusg.swiftstring.paper;

import io.github.odieusg.swiftstring.core.ConfigException;
import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.SwiftSettings;
import io.github.odieusg.swiftstring.core.Swiftstring;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class PaperEntrypoint extends JavaPlugin implements TabExecutor {
    private ConfigManager config;
    private SwiftSettings settings;

    @Override
    public void onEnable() {
        getLogger().info(Swiftstring.loadMessage("Paper", getServer().getMinecraftVersion()));
        config = new ConfigManager(getDataFolder().toPath().resolve("config.toml"));
        String configError = config.loadOrCreate();
        if (configError != null) {
            getLogger().severe(Swiftstring.MOD_NAME
                    + " config could not be loaded, using defaults until it is fixed and reloaded: " + configError);
        }
        settings = new SwiftSettings(config);
        getLogger().info(settings.statusLine(config.loadError()));
        PaperCrossbowPull crossbowPull = new PaperCrossbowPull(settings, getServer());
        getServer().getPluginManager().registerEvents(crossbowPull, this);
        getServer().getScheduler().runTaskTimer(this, new PaperDrawTask(settings, getServer(), crossbowPull), 1L, 1L);

        // A Paper plugin (paper-plugin.yml, needed for the data pack bootstrapper) registers its command itself.
        getServer().getCommandMap().register(Swiftstring.MOD_ID, new SwiftstringCommand());
    }

    private final class SwiftstringCommand extends Command {
        SwiftstringCommand() {
            super(Swiftstring.MOD_ID, "Show or change " + Swiftstring.MOD_NAME + " settings.",
                    "/" + Swiftstring.MOD_ID + " [status | set <key> <value> | reload]", List.of());
            setPermission(Swiftstring.MOD_ID + ".status");
        }

        @Override
        public boolean execute(CommandSender sender, String label, String[] arguments) {
            return onCommand(sender, this, label, arguments);
        }

        @Override
        public List<String> tabComplete(CommandSender sender, String alias, String[] arguments) {
            return onTabComplete(sender, this, alias, arguments);
        }
    }

    SwiftSettings settings() {
        return settings;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] arguments) {
        boolean admin = sender.hasPermission(Swiftstring.MOD_ID + ".admin");
        if ((arguments.length == 0 && !admin) || (arguments.length == 1 && arguments[0].equalsIgnoreCase("status"))) {
            sender.sendMessage(Component.text(settings.statusLine(config.loadError())));
            return true;
        }
        if (!admin) {
            sender.sendMessage(Component.text("You do not have permission to use this command."));
            return true;
        }
        if (arguments.length == 0) {
            StringBuilder text = new StringBuilder(settings.statusLine(config.loadError())).append('\n')
                    .append(Swiftstring.MOD_NAME).append(" settings:");
            for (String key : ConfigManager.keys()) {
                text.append('\n').append(key).append(" = ").append(ConfigManager.displayValue(config.get(key)));
            }
            sender.sendMessage(Component.text(text.toString()));
            return true;
        }
        if (arguments.length == 1 && arguments[0].equalsIgnoreCase("reload")) {
            try {
                int changed = config.reload();
                sender.sendMessage(Component.text("Reloaded " + Swiftstring.MOD_NAME + " config; "
                        + changed + " values changed."));
            } catch (ConfigException | IOException exception) {
                sender.sendMessage(Component.text(exception.getMessage()));
            }
            return true;
        }
        if (arguments.length >= 3 && arguments[0].equalsIgnoreCase("set")) {
            String key = arguments[1];
            String value = String.join(" ", Arrays.copyOfRange(arguments, 2, arguments.length));
            try {
                Object newValue = config.set(key, value);
                String displayedValue = ConfigManager.displayValue(newValue);
                getLogger().info(Swiftstring.MOD_NAME + " config: " + key + " = " + displayedValue);
                sender.sendMessage(Component.text(key + " = " + displayedValue));
            } catch (ConfigException | IOException exception) {
                sender.sendMessage(Component.text(exception.getMessage()));
            }
            return true;
        }
        sender.sendMessage(Component.text("Usage: /" + Swiftstring.MOD_ID + " [status | set <key> <value> | reload]"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] arguments) {
        boolean admin = sender.hasPermission(Swiftstring.MOD_ID + ".admin");
        List<String> options = new ArrayList<>();
        if (arguments.length == 1) {
            options.add("status");
            if (admin) {
                options.addAll(List.of("set", "reload"));
            }
        } else if (!admin) {
            return List.of();
        } else if (arguments.length == 2 && arguments[0].equalsIgnoreCase("set")) {
            options.addAll(ConfigManager.keys());
        } else if (arguments.length == 3 && arguments[0].equalsIgnoreCase("set")) {
            Object current = ConfigManager.keys().contains(arguments[1]) ? config.get(arguments[1]) : null;
            if (current instanceof Boolean) {
                options.addAll(List.of("true", "false"));
            } else if (current != null) {
                options.add(ConfigManager.displayValue(current));
            }
        }
        String typed = arguments.length == 0 ? "" : arguments[arguments.length - 1].toLowerCase(Locale.ROOT);
        options.removeIf(option -> !option.toLowerCase(Locale.ROOT).startsWith(typed));
        return options;
    }
}
