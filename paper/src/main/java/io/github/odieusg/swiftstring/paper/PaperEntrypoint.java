package io.github.odieusg.swiftstring.paper;

import io.github.odieusg.swiftstring.core.ConfigException;
import io.github.odieusg.swiftstring.core.ConfigManager;
import io.github.odieusg.swiftstring.core.DrawMath;
import io.github.odieusg.swiftstring.core.Settings;
import io.github.odieusg.swiftstring.core.Swiftstring;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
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
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Paper side of Swiftstring. Bows (and crossbows when the data pack isn't loaded) get their use-tick count sped
 * up every tick; crossbows get the hidden charge enchantment while drawn, which every client reads.
 */
public final class PaperEntrypoint extends JavaPlugin implements Listener {
    private ConfigManager config;
    private Settings settings;
    private Enchantment bowEnchantment;
    private Enchantment crossbowEnchantment;
    private final Map<UUID, float[]> carry = new HashMap<>();
    /** Use duration seen last tick; on Minecraft 1.21.1 to 1.21.4 a crossbow's depends on its charge time. */
    private final Map<UUID, Integer> lastDuration = new HashMap<>();

    @Override
    public void onEnable() {
        getLogger().info(Swiftstring.loadMessage("Paper", Bukkit.getMinecraftVersion()));
        config = new ConfigManager(getDataFolder().toPath().resolve("config.toml"));
        String error = config.loadOrCreate();
        if (error != null) {
            getLogger().severe(Swiftstring.MOD_NAME + " config could not be loaded, using defaults until it is fixed and reloaded: " + error);
        }
        settings = new Settings(config);
        var registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT);
        bowEnchantment = registry.get(new NamespacedKey(Swiftstring.MOD_ID, "bow_draw"));
        crossbowEnchantment = registry.get(new NamespacedKey(Swiftstring.MOD_ID, "crossbow_charge"));
        if (bowEnchantment == null || crossbowEnchantment == null) {
            getLogger().warning("The Swiftstring data pack isn't loaded, so crossbows will charge faster on the server"
                    + " only (players see the normal animation). Restart the server once to load it.");
        }
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getCommandMap().register(Swiftstring.MOD_ID, new SwiftstringCommand());
        getServer().getScheduler().runTaskTimer(this, this::tick, 1L, 1L);
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            stripAll(player);
        }
    }

    private boolean enchantmentsLoaded() {
        return bowEnchantment != null && crossbowEnchantment != null;
    }

    private void tick() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            ItemStack using = null;
            if (player.hasActiveItem()) {
                EquipmentSlot hand = player.getActiveItemHand();
                ItemStack stack = player.getInventory().getItem(hand);
                Material type = stack.getType();
                if (type == Material.BOW || type == Material.CROSSBOW) {
                    using = stack;
                    prepare(stack);
                    keepDrawnTicks(player, stack);
                    speedUp(player, type, stack);
                } else {
                    lastDuration.remove(player.getUniqueId());
                }
            } else {
                carry.remove(player.getUniqueId());
                lastDuration.remove(player.getUniqueId());
            }
            ItemStack[] contents = player.getInventory().getContents();
            for (int slot = 0; slot < contents.length; slot++) {
                ItemStack stack = contents[slot];
                if (stack != null && !isSameSlot(player, slot, using) && strip(stack)) {
                    player.getInventory().setItem(slot, stack);
                }
            }
            ItemStack cursor = player.getItemOnCursor();
            if (strip(cursor)) {
                player.setItemOnCursor(cursor);
            }
        }
    }

    /**
     * The charge enchantment can arrive (or leave) mid-draw. Where the use duration follows the charge time
     * (Minecraft 1.21.1 to 1.21.4), shift the remaining ticks with it so the ticks already drawn still count.
     */
    private void keepDrawnTicks(Player player, ItemStack stack) {
        int duration = stack.getMaxItemUseDuration(player);
        Integer last = lastDuration.put(player.getUniqueId(), duration);
        if (last != null && last != duration) {
            player.setActiveItemRemainingTime(player.getActiveItemRemainingTime() + duration - last);
        }
    }

    private boolean isSameSlot(Player player, int slot, ItemStack using) {
        if (using == null || !player.hasActiveItem()) {
            return false;
        }
        EquipmentSlot hand = player.getActiveItemHand();
        int handSlot = hand == EquipmentSlot.OFF_HAND ? 40 : player.getInventory().getHeldItemSlot();
        return slot == handSlot;
    }

    private void speedUp(Player player, Material type, ItemStack stack) {
        float[] state = carry.computeIfAbsent(player.getUniqueId(), id -> new float[1]);
        int extra = 0;
        if (type == Material.BOW && settings.bowEnabled()) {
            extra = DrawMath.extraTicks(state, DrawMath.VANILLA_BOW_TICKS, settings.bowDrawTicks());
        } else if (type == Material.CROSSBOW && settings.crossbowEnabled()
                && (crossbowEnchantment == null || !stack.containsEnchantment(crossbowEnchantment))) {
            extra = DrawMath.extraTicks(state, DrawMath.VANILLA_CROSSBOW_TICKS, settings.crossbowChargeTicks());
        } else {
            state[0] = 0F;
        }
        if (extra != 0) {
            int remaining = player.getActiveItemRemainingTime();
            if (remaining > 1) {
                player.setActiveItemRemainingTime(Math.max(1, Math.min(72000, remaining - extra)));
            }
        }
    }

    /** Puts the right hidden enchantment on a bow or crossbow being drawn (mutates the item in place). */
    private void prepare(ItemStack stack) {
        Enchantment wanted = null;
        int level = 0;
        if (enchantmentsLoaded() && settings.clientAnimation()) {
            if (stack.getType() == Material.CROSSBOW && settings.crossbowEnabled()) {
                wanted = crossbowEnchantment;
                level = DrawMath.crossbowLevel(settings.crossbowChargeTicks());
            } else if (stack.getType() == Material.BOW && settings.bowEnabled()) {
                wanted = bowEnchantment;
                level = DrawMath.bowLevel(settings.bowDrawTicks());
            }
        }
        if (wanted == null) {
            strip(stack);
            return;
        }
        Enchantment other = wanted == bowEnchantment ? crossbowEnchantment : bowEnchantment;
        if (stack.getEnchantmentLevel(wanted) == level && !stack.containsEnchantment(other)) {
            return;
        }
        ItemMeta meta = stack.getItemMeta();
        boolean plain = !meta.hasEnchants() && !meta.hasEnchantmentGlintOverride();
        meta.removeEnchant(other);
        meta.addEnchant(wanted, level, true);
        if (plain) {
            // Keep a plain item looking plain while the hidden enchantment is on it.
            meta.setEnchantmentGlintOverride(false);
        }
        stack.setItemMeta(meta);
    }

    /** Takes the hidden enchantments off; returns whether anything changed. */
    private boolean strip(ItemStack stack) {
        if (stack == null || !enchantmentsLoaded()) {
            return false;
        }
        Material type = stack.getType();
        if (type != Material.BOW && type != Material.CROSSBOW) {
            return false;
        }
        if (!stack.containsEnchantment(bowEnchantment) && !stack.containsEnchantment(crossbowEnchantment)) {
            return false;
        }
        ItemMeta meta = stack.getItemMeta();
        meta.removeEnchant(bowEnchantment);
        meta.removeEnchant(crossbowEnchantment);
        if (!meta.hasEnchants() && Boolean.FALSE.equals(meta.getEnchantmentGlintOverride())) {
            meta.setEnchantmentGlintOverride(null);
        }
        stack.setItemMeta(meta);
        return true;
    }

    private void stripAll(Player player) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int slot = 0; slot < contents.length; slot++) {
            if (strip(contents[slot])) {
                player.getInventory().setItem(slot, contents[slot]);
            }
        }
        ItemStack cursor = player.getItemOnCursor();
        if (strip(cursor)) {
            player.setItemOnCursor(cursor);
        }
    }

    // Right-clicks at the air arrive as "cancelled" events, so this checks the item-use result instead.
    @EventHandler(priority = EventPriority.MONITOR)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.useItemInHand() == org.bukkit.event.Event.Result.DENY || event.getPlayer().hasActiveItem()) {
            return;
        }
        EquipmentSlot hand = event.getHand();
        if (hand == null) {
            return;
        }
        ItemStack stack = event.getPlayer().getInventory().getItem(hand);
        if (stack.getType() == Material.BOW || stack.getType() == Material.CROSSBOW) {
            // Ready before the draw starts, so the client sees the right charge time from the first tick.
            prepare(stack);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        ItemStack stack = event.getEntity().getItemStack();
        if (strip(stack)) {
            event.getEntity().setItemStack(stack);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        carry.remove(event.getPlayer().getUniqueId());
        lastDuration.remove(event.getPlayer().getUniqueId());
        stripAll(event.getPlayer());
    }

    private final class SwiftstringCommand extends Command {
        SwiftstringCommand() {
            super(Swiftstring.MOD_ID, "Manage " + Swiftstring.MOD_NAME + " settings.",
                    "/" + Swiftstring.MOD_ID + " <status|set|reload>", List.of());
            setPermission(Swiftstring.MOD_ID + ".admin");
        }

        @Override
        public boolean execute(CommandSender sender, String label, String[] args) {
            if (!sender.hasPermission(Swiftstring.MOD_ID + ".admin")) {
                sender.sendMessage("You do not have permission to use this command.");
                return true;
            }
            if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
                StringBuilder text = new StringBuilder(Swiftstring.MOD_NAME + " settings:");
                for (String key : ConfigManager.keys()) {
                    text.append("\n  ").append(key).append(" = ").append(ConfigManager.displayValue(config.get(key)));
                }
                text.append("\n  draw enchantments loaded: ").append(enchantmentsLoaded() ? "yes"
                        : "no (crossbows charge faster on the server only; restart once to load them)");
                if (config.loadError() != null) {
                    text.append("\n  config error: ").append(config.loadError());
                }
                sender.sendMessage(text.toString());
                return true;
            }
            try {
                if (args[0].equalsIgnoreCase("reload") && args.length == 1) {
                    int changed = config.reload();
                    sender.sendMessage("Reloaded " + Swiftstring.MOD_NAME + " config; " + changed + " values changed.");
                    return true;
                }
                if (args[0].equalsIgnoreCase("set") && args.length >= 3) {
                    String value = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));
                    String shown = ConfigManager.displayValue(config.set(args[1], value));
                    getLogger().info(Swiftstring.MOD_NAME + " config: " + args[1] + " = " + shown);
                    sender.sendMessage(args[1] + " = " + shown);
                    return true;
                }
            } catch (ConfigException | IOException exception) {
                sender.sendMessage(exception.getMessage());
                return true;
            }
            sender.sendMessage("Usage: " + getUsage().replace("<status|set|reload>", "status | set <key> <value> | reload"));
            return true;
        }

        @Override
        public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
            List<String> options = new ArrayList<>();
            if (!sender.hasPermission(Swiftstring.MOD_ID + ".admin")) {
                return options;
            }
            if (args.length == 1) {
                options.addAll(List.of("status", "set", "reload"));
            } else if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
                options.addAll(ConfigManager.keys());
            } else if (args.length == 3 && args[0].equalsIgnoreCase("set")
                    && ConfigManager.keys().contains(args[1].toLowerCase())) {
                if (config.get(args[1].toLowerCase()) instanceof Boolean) {
                    options.addAll(List.of("true", "false"));
                }
            }
            String last = args.length == 0 ? "" : args[args.length - 1].toLowerCase();
            options.removeIf(option -> !option.toLowerCase().startsWith(last));
            return options;
        }
    }
}
