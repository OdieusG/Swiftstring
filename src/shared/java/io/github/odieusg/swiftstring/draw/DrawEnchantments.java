package io.github.odieusg.swiftstring.draw;

import io.github.odieusg.swiftstring.compat.Compat;
import io.github.odieusg.swiftstring.core.DrawMath;
import io.github.odieusg.swiftstring.core.Settings;
import io.github.odieusg.swiftstring.core.Swiftstring;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * Two hidden enchantments (from the mod's data pack) that ride on a bow or crossbow only while a player draws it.
 *
 * <p>{@code swiftstring:crossbow_charge} changes Minecraft's own crossbow charge time, which every client reads,
 * so even players without the mod see the crossbow load faster. {@code swiftstring:bow_draw} does nothing by
 * itself; its level tells a client with Swiftstring how long the bow draw takes. Both come off again as soon as
 * the draw ends, so stored items never keep them. Adding an enchantment would make the item shimmer, so the
 * glint is turned off for the draw when the item had none before.
 */
public final class DrawEnchantments {
    public static final ResourceKey<Enchantment> BOW = Compat.enchantmentKey(Swiftstring.MOD_ID, "bow_draw");
    public static final ResourceKey<Enchantment> CROSSBOW = Compat.enchantmentKey(Swiftstring.MOD_ID, "crossbow_charge");

    private static volatile MinecraftServer cachedServer;
    private static volatile Holder<Enchantment> bowHolder;
    private static volatile Holder<Enchantment> crossbowHolder;

    private DrawEnchantments() {
    }

    /** Whether the data pack's enchantments are loaded on this server. */
    public static boolean available(MinecraftServer server) {
        refresh(server);
        return bowHolder != null && crossbowHolder != null;
    }

    /** Puts the right enchantment on the item a player starts drawing, or takes it off if it shouldn't be there. */
    public static void prepare(ServerPlayer player, ItemStack stack) {
        Settings settings = SwiftstringRuntime.settings();
        MinecraftServer server = Compat.server(player);
        if (settings == null || server == null || stack.isEmpty()) {
            return;
        }
        refresh(server);
        Holder<Enchantment> wanted = null;
        int level = 0;
        if (settings.clientAnimation()) {
            if (stack.getItem() instanceof CrossbowItem && settings.crossbowEnabled()) {
                wanted = crossbowHolder;
                level = DrawMath.crossbowLevel(settings.crossbowChargeTicks());
            } else if (stack.getItem() instanceof BowItem && settings.bowEnabled()) {
                wanted = bowHolder;
                level = DrawMath.bowLevel(settings.bowDrawTicks());
            }
        }
        if (wanted == null) {
            strip(stack);
            return;
        }
        Holder<Enchantment> holder = wanted;
        int wantedLevel = level;
        ItemEnchantments current = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        boolean correct = false;
        boolean other = false;
        boolean ours = false;
        for (Holder<Enchantment> enchantment : current.keySet()) {
            if (isOurs(enchantment)) {
                ours = true;
                if (enchantment.is(keyOf(holder)) && current.getLevel(enchantment) == wantedLevel) {
                    correct = true;
                }
            } else {
                other = true;
            }
        }
        if (correct && countOurs(current) == 1) {
            return;
        }
        if (!other && !ours && !stack.has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)) {
            // Keep a plain item looking plain while the hidden enchantment is on it.
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
        }
        EnchantmentHelper.updateEnchantments(stack, mutable -> {
            mutable.removeIf(DrawEnchantments::isOurs);
            mutable.set(holder, wantedLevel);
        });
    }

    /** Takes Swiftstring's enchantments (and the glint override that came with them) off an item. */
    public static void strip(ItemStack stack) {
        if (!isMarked(stack)) {
            return;
        }
        EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.removeIf(DrawEnchantments::isOurs));
        ItemEnchantments left = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        // An item with no enchantments doesn't shimmer anyway, so a "no glint" override on it does nothing.
        if (left.isEmpty() && Boolean.FALSE.equals(stack.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE))) {
            stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        }
    }

    public static boolean isMarked(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        return enchantments != null && countOurs(enchantments) > 0;
    }

    public static boolean hasCrossbowEnchantment(ItemStack stack) {
        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null) {
            return false;
        }
        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            if (enchantment.is(CROSSBOW)) {
                return true;
            }
        }
        return false;
    }

    /** Bow draw ticks the server put on this bow, or 0 when there are none. */
    public static int bowTicksOn(ItemStack stack) {
        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null) {
            return 0;
        }
        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            if (enchantment.is(BOW)) {
                return enchantments.getLevel(enchantment);
            }
        }
        return 0;
    }

    /** Checks a player's inventory every tick and takes the enchantments off anything not being drawn. */
    public static void tick(MinecraftServer server) {
        for (ServerPlayer player : Compat.players(server)) {
            ItemStack using = player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY;
            if (!using.isEmpty() && (using.getItem() instanceof BowItem || using.getItem() instanceof CrossbowItem)) {
                prepare(player, using);
            }
            Inventory inventory = player.getInventory();
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (stack != using) {
                    strip(stack);
                }
            }
            ItemStack carried = player.containerMenu.getCarried();
            if (carried != using) {
                strip(carried);
            }
        }
    }

    /** Takes the enchantments off everything a player holds, for logging out and saving. */
    public static void stripAll(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            strip(inventory.getItem(slot));
        }
        strip(player.containerMenu.getCarried());
    }

    private static boolean isOurs(Holder<Enchantment> enchantment) {
        return enchantment.is(BOW) || enchantment.is(CROSSBOW);
    }

    private static int countOurs(ItemEnchantments enchantments) {
        int count = 0;
        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            if (isOurs(enchantment)) {
                count++;
            }
        }
        return count;
    }

    private static ResourceKey<Enchantment> keyOf(Holder<Enchantment> holder) {
        return holder.is(BOW) ? BOW : CROSSBOW;
    }

    private static void refresh(MinecraftServer server) {
        if (server == cachedServer) {
            return;
        }
        Optional<? extends Holder<Enchantment>> bow = Compat.enchantment(server, BOW);
        Optional<? extends Holder<Enchantment>> crossbow = Compat.enchantment(server, CROSSBOW);
        bowHolder = bow.isPresent() ? bow.get() : null;
        crossbowHolder = crossbow.isPresent() ? crossbow.get() : null;
        cachedServer = server;
    }
}
