package io.github.odieusg.swiftstring;

import io.github.odieusg.swiftstring.core.DrawTimes;
import io.github.odieusg.swiftstring.core.Swiftstring;
import io.github.odieusg.swiftstring.core.SwiftSettings;
import net.minecraft.network.protocol.common.ClientboundCustomReportDetailsPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;

/**
 * Sends the draw times to players, so a player who also has Swiftstring sees their bow and
 * crossbow animate at the server's speed. It rides on vanilla's "server-provided debug details"
 * packet, which every client accepts: a vanilla client only keeps it for crash reports, so
 * players without the mod are unaffected and nothing extra is needed on any loader.
 */
public final class SwiftstringSync {
    public static final String KEY = Swiftstring.MOD_ID;

    private SwiftstringSync() {
    }

    public static DrawTimes timesToSend() {
        SwiftSettings settings = SwiftstringRuntime.settings();
        if (settings == null || !settings.syncToClients()) {
            return DrawTimes.VANILLA;
        }
        return settings.drawTimes();
    }

    public static void send(ServerPlayer player) {
        player.connection.send(new ClientboundCustomReportDetailsPacket(Map.of(KEY, timesToSend().encode())));
    }

    public static void sendToAll(MinecraftServer server) {
        if (server == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            send(player);
        }
    }
}
