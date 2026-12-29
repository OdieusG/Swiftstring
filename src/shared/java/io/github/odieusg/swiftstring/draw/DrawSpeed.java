package io.github.odieusg.swiftstring.draw;

import io.github.odieusg.swiftstring.compat.Compat;
import io.github.odieusg.swiftstring.core.DrawMath;
import io.github.odieusg.swiftstring.core.Settings;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

/**
 * Speeds up the use-tick count of a drawn bow (and of a crossbow when the charge enchantment can't be used).
 * Runs on both sides: the server changes the real timing, and a client with Swiftstring installed changes what
 * the bow looks like, reading the draw time the server put on the bow.
 */
public final class DrawSpeed {
    private DrawSpeed() {
    }

    /** Extra use ticks to take off this tick; 0 leaves the draw alone. */
    public static int extraTicks(LivingEntity entity, ItemStack stack, float[] carry) {
        if (stack.isEmpty()) {
            carry[0] = 0F;
            return 0;
        }
        boolean client = Compat.isClientSide(entity.level());
        if (stack.getItem() instanceof BowItem) {
            int target = client ? DrawEnchantments.bowTicksOn(stack) : serverBowTicks(entity);
            return DrawMath.extraTicks(carry, DrawMath.VANILLA_BOW_TICKS, target);
        }
        if (stack.getItem() instanceof CrossbowItem && !client) {
            Settings settings = SwiftstringRuntime.settings();
            // With the charge enchantment on the crossbow, Minecraft's own charge time is already right.
            if (settings != null && entity instanceof Player && settings.crossbowEnabled()
                    && !DrawEnchantments.hasCrossbowEnchantment(stack)) {
                return DrawMath.extraTicks(carry, DrawMath.VANILLA_CROSSBOW_TICKS, settings.crossbowChargeTicks());
            }
        }
        carry[0] = 0F;
        return 0;
    }

    private static int serverBowTicks(LivingEntity entity) {
        Settings settings = SwiftstringRuntime.settings();
        if (settings == null || !(entity instanceof Player) || !settings.bowEnabled()) {
            return 0;
        }
        return settings.bowDrawTicks();
    }
}
