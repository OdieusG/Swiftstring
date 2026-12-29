package io.github.odieusg.swiftstring.paper;

import io.github.odieusg.swiftstring.core.DrawMath;
import io.github.odieusg.swiftstring.core.DrawTimes;
import io.github.odieusg.swiftstring.core.SwiftSettings;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Paper has no mixins, so every tick this moves each drawing player's bow or crossbow further
 * along: it sets the item's remaining use time as if the player had held it longer. Vanilla then
 * does the rest, so the arrow's power (bow) and the moment the crossbow loads follow the settings.
 * Mobs (skeletons, pillagers and others) only when affect_mobs is on.
 */
final class PaperDrawTask implements Runnable {
    private final SwiftSettings settings;
    private final Server server;
    private final PaperCrossbowPull crossbowPull;
    /** Per entity: real ticks held in the current draw, and the used time we last set. */
    private final Map<UUID, Draw> draws = new HashMap<>();

    PaperDrawTask(SwiftSettings settings, Server server, PaperCrossbowPull crossbowPull) {
        this.settings = settings;
        this.server = server;
        this.crossbowPull = crossbowPull;
    }

    @Override
    public void run() {
        Set<UUID> seen = new HashSet<>();
        for (Player player : server.getOnlinePlayers()) {
            boolean chargingCrossbow = player.isHandRaised() && player.getActiveItem() != null
                    && player.getActiveItem().getType() == Material.CROSSBOW;
            crossbowPull.stripAllBut(player, chargingCrossbow ? player.getActiveItemHand() : null);
        }
        if (!settings.enabled()) {
            draws.clear();
            return;
        }
        DrawTimes times = settings.drawTimes();
        for (Player player : server.getOnlinePlayers()) {
            if (settings.crossbowHoldToFire() && holdToFire(player)) {
                continue;
            }
            speedUp(player, times, seen);
        }
        if (times.affectMobs()) {
            for (World world : server.getWorlds()) {
                for (Mob mob : world.getEntitiesByClass(Mob.class)) {
                    if (mob.isHandRaised()) {
                        speedUp(mob, times, seen);
                    }
                }
            }
        }
        draws.keySet().retainAll(seen);
    }

    private void speedUp(LivingEntity entity, DrawTimes times, Set<UUID> seen) {
        ItemStack item = entity.getActiveItem();
        Material type = item == null ? Material.AIR : item.getType();
        boolean bow = type == Material.BOW && times.bowDrawTicks() != DrawMath.VANILLA_BOW_DRAW_TICKS;
        // With the hidden enchantment on, the crossbow's own charge time is already the faster one.
        boolean crossbow = type == Material.CROSSBOW
                && times.crossbowChargeTicks() != DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS
                && !PaperCrossbowPull.isCharged(item) && !crossbowPull.has(item);
        if (!entity.isHandRaised() || (!bow && !crossbow)) {
            return;
        }
        seen.add(entity.getUniqueId());
        int used = entity.getActiveItemUsedTime();
        int total = used + entity.getActiveItemRemainingTime();
        Draw draw = draws.get(entity.getUniqueId());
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
            entity.setActiveItemRemainingTime(total - wanted);
        }
        draws.put(entity.getUniqueId(), new Draw(type, real, Math.max(wanted, used)));
        if (crossbow && entity instanceof Player player && settings.crossbowHoldToFire() && !loadsWhileHeld()
                && Math.max(wanted, used) >= vanillaChargeTicks(item)) {
            // Minecraft 1.21.1 to 1.21.4 only load a crossbow when it is let go, so let go for the player.
            release(player);
        }
    }

    /**
     * Rapid fire: a crossbow that is loaded while the use button is still held stops being drawn.
     * The player's game then uses it again (the button is still down), which fires it the normal way.
     */
    private boolean holdToFire(Player player) {
        ItemStack item = player.getActiveItem();
        if (!player.isHandRaised() || item == null || item.getType() != Material.CROSSBOW || !PaperCrossbowPull.isCharged(item)) {
            return false;
        }
        player.clearActiveItem();
        draws.remove(player.getUniqueId());
        return true;
    }

    private boolean loadsWhileHeld() {
        return PaperCrossbowPull.supported(server.getMinecraftVersion());
    }

    private static int vanillaChargeTicks(ItemStack item) {
        int quickCharge = item.getEnchantmentLevel(org.bukkit.enchantments.Enchantment.QUICK_CHARGE);
        return Math.max(1, (int) Math.floor((1.25F - 0.25F * quickCharge) * 20.0F));
    }

    /** Lets go of the item as if the player released the button (Paper runs with Mojang's names). */
    private void release(Player player) {
        try {
            Object handle = player.getClass().getMethod("getHandle").invoke(player);
            handle.getClass().getMethod("releaseUsingItem").invoke(handle);
            draws.remove(player.getUniqueId());
        } catch (ReflectiveOperationException | RuntimeException exception) {
            // Not available: the crossbow loads when the player lets go, as in vanilla.
        }
    }

    /** Crossbow ticks held, stretched so the configured ticks count as vanilla's 25. */
    static int scaledCrossbowTicks(int realTicks, int chargeTicks) {
        long scaled = (long) realTicks * DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS / Math.max(1, chargeTicks);
        return (int) Math.min(Integer.MAX_VALUE / 2, scaled);
    }

    private record Draw(Material type, int realTicks, int lastSet) {
    }
}
