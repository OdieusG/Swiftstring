package io.github.odieusg.swiftstring;

import io.github.odieusg.swiftstring.compat.Compat;
import io.github.odieusg.swiftstring.core.DrawMath;
import io.github.odieusg.swiftstring.core.DrawTimes;
import io.github.odieusg.swiftstring.core.SwiftSettings;
import io.github.odieusg.swiftstring.core.Swiftstring;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.Optional;

/**
 * The hidden swiftstring:crossbow_charge enchantment (from the mod's data pack). Every client reads
 * a crossbow's charge time from its enchantments, so while it is on a crossbow even players without
 * the mod see the faster pull. It goes on when a player starts charging and comes off as soon as the
 * charge ends, so stored items never keep it. Minecraft 1.21.5 and later only: earlier versions tie
 * the length of the draw to the charge time, which a change mid-draw would break.
 */
public final class CrossbowPull {
    public static final ResourceKey<Enchantment> KEY = Compat.enchantmentKey(Swiftstring.MOD_ID, "crossbow_charge");

    private CrossbowPull() {
    }

    /** Whether this Minecraft version keeps a crossbow's draw length apart from its charge time. */
    public static boolean supported() {
        String[] parts = BuildInfo.MINECRAFT_VERSION.split("\\.");
        try {
            int major = Integer.parseInt(parts[0]);
            int minor = Integer.parseInt(parts[1]);
            int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
            return major > 1 || minor > 21 || (minor == 21 && patch >= 5);
        } catch (RuntimeException exception) {
            return false;
        }
    }

    public static boolean isOurs(Holder<Enchantment> enchantment) {
        return enchantment.is(KEY);
    }

    /** Whether the crossbow carries the hidden enchantment (its charge time already includes it). */
    public static boolean has(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null || enchantments.isEmpty()) {
            return false;
        }
        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            if (isOurs(enchantment)) {
                return true;
            }
        }
        return false;
    }

    /** Puts the enchantment on a crossbow a player is about to charge, when the settings ask for it. */
    public static void prepare(ServerPlayer player, ItemStack stack) {
        strip(stack);
        SwiftSettings settings = SwiftstringRuntime.settings();
        if (settings == null || !settings.enabled() || !settings.crossbowPullForEveryone() || !supported()
                || !(stack.getItem() instanceof CrossbowItem) || CrossbowItem.isCharged(stack)) {
            return;
        }
        DrawTimes times = settings.drawTimes();
        if (times.crossbowChargeTicks() == DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS) {
            return;
        }
        Optional<? extends Holder<Enchantment>> found =
                player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(KEY);
        if (found.isEmpty()) {
            return;
        }
        Holder<Enchantment> holder = found.get();
        int vanilla = (int) Math.floor(EnchantmentHelper.modifyCrossbowChargingTime(stack, player, 1.25F) * 20.0F);
        int target = DrawMath.scaledCrossbowCharge(vanilla, times.crossbowChargeTicks());
        int level = DrawMath.crossbowLevel(vanilla, target);
        if (level == 0) {
            return;
        }
        boolean plain = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
        if (plain && !stack.has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)) {
            // An enchanted item shimmers; keep a plain crossbow looking plain while it charges.
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
        }
        int chosen = level;
        EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.set(holder, chosen));
        // The game's own number now decides; nudge the level if rounding came out a tick off.
        int got = CrossbowItem.getChargeDuration(stack, player);
        if (got != target && level + target - got >= DrawMath.MIN_LEVEL && level + target - got <= DrawMath.MAX_LEVEL) {
            int fixed = level + target - got;
            EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.set(holder, fixed));
        }
    }

    /** Takes the enchantment (and the no-shimmer setting that came with it) off an item. */
    public static void strip(ItemStack stack) {
        if (!has(stack)) {
            return;
        }
        EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.removeIf(CrossbowPull::isOurs));
        ItemEnchantments left = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        // An item with no enchantments doesn't shimmer anyway, so the override only matters with some left.
        if (left.isEmpty() && Boolean.FALSE.equals(stack.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE))) {
            stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        }
    }

    /** Takes it off everything a player has except the crossbow being charged right now. */
    public static void stripAllBut(Player player, ItemStack keep) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack != keep) {
                strip(stack);
            }
        }
        ItemStack carried = player.containerMenu.getCarried();
        if (carried != keep) {
            strip(carried);
        }
    }
}
