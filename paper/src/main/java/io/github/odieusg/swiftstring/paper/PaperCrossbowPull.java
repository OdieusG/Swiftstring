package io.github.odieusg.swiftstring.paper;

import io.github.odieusg.swiftstring.core.DrawMath;
import io.github.odieusg.swiftstring.core.DrawTimes;
import io.github.odieusg.swiftstring.core.SwiftSettings;
import io.github.odieusg.swiftstring.core.Swiftstring;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Server;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.CrossbowMeta;
import org.bukkit.inventory.meta.ItemMeta;


/**
 * Paper side of the hidden swiftstring:crossbow_charge enchantment (its data pack comes from
 * PaperBootstrap): puts it on a crossbow when a player starts charging and takes it off again.
 * Minecraft 1.21.5 and later only, as on the other loaders.
 */
final class PaperCrossbowPull implements Listener {
    static final NamespacedKey KEY = new NamespacedKey(Swiftstring.MOD_ID, "crossbow_charge");

    private final SwiftSettings settings;
    private final Server server;

    PaperCrossbowPull(SwiftSettings settings, Server server) {
        this.settings = settings;
        this.server = server;
    }

    static boolean supported(String minecraftVersion) {
        String[] parts = minecraftVersion.split("\\.");
        try {
            int major = Integer.parseInt(parts[0]);
            int minor = Integer.parseInt(parts[1]);
            int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
            return major > 1 || minor > 21 || (minor == 21 && patch >= 5);
        } catch (RuntimeException exception) {
            return false;
        }
    }

    private Enchantment enchantment() {
        return Registry.ENCHANTMENT.get(KEY);
    }

    static boolean isCharged(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        return meta instanceof CrossbowMeta crossbowMeta && crossbowMeta.hasChargedProjectiles();
    }

    boolean has(ItemStack item) {
        if (item == null || item.getType() != Material.CROSSBOW) {
            return false;
        }
        Enchantment enchantment = enchantment();
        return enchantment != null && item.containsEnchantment(enchantment);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInteract(PlayerInteractEvent event) {
        // Right-clicks at the air come in already cancelled, so cancelled events count too.
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        EquipmentSlot hand = event.getHand();
        if (hand != EquipmentSlot.HAND && hand != EquipmentSlot.OFF_HAND) {
            return;
        }
        Player player = event.getPlayer();
        PlayerInventory inventory = player.getInventory();
        ItemStack item = inventory.getItem(hand);
        if (item == null || item.getType() != Material.CROSSBOW || player.isHandRaised()) {
            return;
        }
        ItemStack changed = prepared(item.clone());
        if (changed != null) {
            inventory.setItem(hand, changed);
        }
    }

    /** The crossbow with the enchantment on (or off) as the settings want, or null for no change. */
    private ItemStack prepared(ItemStack item) {
        boolean had = has(item);
        strip(item);
        Enchantment enchantment = enchantment();
        DrawTimes times = settings.drawTimes();
        if (!settings.enabled() || !settings.crossbowPullForEveryone() || enchantment == null || isCharged(item)
                || times.crossbowChargeTicks() == DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS
                || !supported(server.getMinecraftVersion())) {
            return had ? item : null;
        }
        ItemMeta meta = item.getItemMeta();
        int quickCharge = meta.getEnchantLevel(Enchantment.QUICK_CHARGE);
        int vanilla = (int) Math.floor((1.25F - 0.25F * quickCharge) * 20.0F);
        int target = DrawMath.scaledCrossbowCharge(vanilla, times.crossbowChargeTicks());
        int level = DrawMath.crossbowLevel(vanilla, target);
        if (level == 0) {
            return had ? item : null;
        }
        if (!meta.hasEnchants() && !meta.hasEnchantmentGlintOverride()) {
            // An enchanted item shimmers; keep a plain crossbow looking plain while it charges.
            meta.setEnchantmentGlintOverride(false);
        }
        meta.addEnchant(enchantment, level, true);
        item.setItemMeta(meta);
        return item;
    }

    /** Takes the enchantment (and the no-shimmer setting that came with it) off; true when it changed. */
    boolean strip(ItemStack item) {
        if (!has(item)) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        meta.removeEnchant(enchantment());
        if (!meta.hasEnchants() && Boolean.FALSE.equals(meta.getEnchantmentGlintOverride())) {
            meta.setEnchantmentGlintOverride(null);
        }
        item.setItemMeta(meta);
        return true;
    }

    /** Takes it off every crossbow a player has, except the one in the hand they are charging with. */
    void stripAllBut(Player player, EquipmentSlot charging) {
        PlayerInventory inventory = player.getInventory();
        ItemStack[] contents = inventory.getContents();
        int mainSlot = inventory.getHeldItemSlot();
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack item = contents[slot];
            if (item == null || item.getType() != Material.CROSSBOW) {
                continue;
            }
            if ((charging == EquipmentSlot.HAND && slot == mainSlot) || (charging == EquipmentSlot.OFF_HAND && slot == 40)) {
                continue;
            }
            if (strip(item)) {
                inventory.setItem(slot, item);
            }
        }
        ItemStack cursor = player.getItemOnCursor();
        if (strip(cursor)) {
            player.setItemOnCursor(cursor);
        }
    }

    @EventHandler
    public void onItemSpawn(ItemSpawnEvent event) {
        ItemStack item = event.getEntity().getItemStack();
        if (strip(item)) {
            event.getEntity().setItemStack(item);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stripAllBut(event.getPlayer(), null);
    }
}
