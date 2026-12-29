package io.github.odieusg.swiftstring.compat;

import java.util.function.Predicate;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.arguments.StringArgumentType;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.server.level.ServerPlayer;

/** Small API differences between Minecraft versions (Minecraft 1.21.10). */
public final class Compat {
    private Compat() {
    }



    public static ArgumentType<Integer> intArg(int min) {
        return IntegerArgumentType.integer(min);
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

    public static boolean isClientSide(Level level) {
        return level.isClientSide();
    }

    public static ResourceKey<Enchantment> enchantmentKey(String namespace, String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    public static Optional<? extends Holder<Enchantment>> enchantment(MinecraftServer server, ResourceKey<Enchantment> key) {
        return server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key);
    }

    public static MinecraftServer server(ServerPlayer player) {
        return ((ServerLevel) player.level()).getServer();
    }

    public static List<ServerPlayer> players(MinecraftServer server) {
        return server.getPlayerList().getPlayers();
    }
}
