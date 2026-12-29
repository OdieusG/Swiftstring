package io.github.odieusg.swiftstring.paper;

import io.github.odieusg.swiftstring.core.DrawMath;
import io.github.odieusg.swiftstring.core.DrawTimes;
import io.github.odieusg.swiftstring.core.SwiftSettings;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CrossbowMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Paper has no mixins, so every tick this moves each drawing player's bow or crossbow further
 * along: it sets the item's remaining use time as if the player had held it longer. Vanilla then
 * does the rest, so the arrow's power (bow) and the moment the crossbow loads follow the settings.
 */
final class PaperDrawTask implements Runnable {
    private final SwiftSettings settings;
    private final Server server;
    /** Per player: real ticks held in the current draw, and the used time we last set. */
    private final Map<UUID, Draw> draws = new HashMap<>();

    PaperDrawTask(SwiftSettings settings, Server server) {
        this.settings = settings;
        this.server = server;
    }

    @Override
    public void run() {
        if (!settings.enabled()) {
            draws.clear();
            return;
        }
        DrawTimes times = settings.drawTimes();
        draws.keySet().removeIf(id -> server.getPlayer(id) == null);
        for (Player player : server.getOnlinePlayers()) {
            ItemStack item = player.getActiveItem();
            Material type = item == null ? Material.AIR : item.getType();
            boolean bow = type == Material.BOW && times.bowDrawTicks() != DrawMath.VANILLA_BOW_DRAW_TICKS;
            boolean crossbow = type == Material.CROSSBOW
                    && times.crossbowChargeTicks() != DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS
                    && !isCharged(item);
            if (!player.isHandRaised() || (!bow && !crossbow)) {
                draws.remove(player.getUniqueId());
                continue;
            }
            int used = player.getActiveItemUsedTime();
            int total = used + player.getActiveItemRemainingTime();
            Draw draw = draws.get(player.getUniqueId());
            int real;
            if (draw == null || draw.type != type || used < draw.lastSet) {
                real = Math.max(0, used);
            } else {
                real = draw.realTicks + 1;
            }
            int wanted = bow
                    ? DrawMath.scaledBowTicks(real, times.bowDrawTicks())
                    : scaledCrossbowTicks(real, times.crossbowChargeTicks());
            wanted = Math.min(wanted, total - 1);
            if (wanted > used) {
                player.setActiveItemRemainingTime(total - wanted);
            }
            draws.put(player.getUniqueId(), new Draw(type, real, Math.max(wanted, used)));
        }
    }

    /** Crossbow ticks held, stretched so the configured ticks count as vanilla's 25. */
    static int scaledCrossbowTicks(int realTicks, int chargeTicks) {
        long scaled = (long) realTicks * DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS / Math.max(1, chargeTicks);
        return (int) Math.min(Integer.MAX_VALUE / 2, scaled);
    }

    private static boolean isCharged(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        return meta instanceof CrossbowMeta crossbowMeta && crossbowMeta.hasChargedProjectiles();
    }

    private record Draw(Material type, int realTicks, int lastSet) {
    }
}
