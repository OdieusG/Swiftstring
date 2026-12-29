package io.github.odieusg.swiftstring.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import java.util.function.Predicate;

/** Small API differences between Minecraft versions (26.4 and later). */
public final class Compat {
    private Compat() {
    }

    /** Who may use the operator-only /swiftstring commands (gamemaster, like vanilla). */
    public static Predicate<CommandSourceStack> operatorRequirement() {
        return Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));
    }

    public static boolean isOperator(CommandSourceStack source) {
        return source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    public static ArgumentType<String> greedyString() {
        return StringArgument.greedyString();
    }

    public static ResourceKey<Enchantment> enchantmentKey(String namespace, String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(namespace, path));
    }
}
