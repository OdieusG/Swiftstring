package io.github.odieusg.swiftstring.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.function.Predicate;

/** Small API differences between Minecraft versions (1.21.1 to 1.21.10). */
public final class Compat {
    private Compat() {
    }

    /** Who may use the operator-only /swiftstring commands (permission level 2, like vanilla). */
    public static Predicate<CommandSourceStack> operatorRequirement() {
        return Compat::isOperator;
    }

    public static boolean isOperator(CommandSourceStack source) {
        return source.hasPermission(2);
    }

    public static ArgumentType<String> greedyString() {
        return StringArgumentType.greedyString();
    }

    public static ResourceKey<Enchantment> enchantmentKey(String namespace, String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }
}
