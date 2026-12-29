package io.github.odieusg.swiftstring.mixin;

import io.github.odieusg.swiftstring.CrossbowPull;
import io.github.odieusg.swiftstring.SwiftstringRuntime;
import io.github.odieusg.swiftstring.core.DrawMath;
import io.github.odieusg.swiftstring.core.DrawTimes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * Faster crossbow charge. getChargeDuration decides when a player's crossbow loads (server) and,
 * on a client, how fast the crossbow model and first-person crossbow pull back. Quick Charge is
 * already in vanilla's number, so it keeps its share. Mobs only when affect_mobs is on.
 */
@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {
    @Inject(method = "getChargeDuration", at = @At("RETURN"), cancellable = true)
    private static void swiftstring$fasterCharge(ItemStack crossbow, LivingEntity user, CallbackInfoReturnable<Integer> cir) {
        // With the hidden enchantment on, vanilla's number already is the faster one.
        if (user == null || !(crossbow.getItem() instanceof CrossbowItem) || CrossbowPull.has(crossbow)) {
            return;
        }
        DrawTimes times = SwiftstringRuntime.times(user.level().isClientSide());
        if (!times.appliesTo(user instanceof Player)) {
            return;
        }
        cir.setReturnValue(DrawMath.scaledCrossbowCharge(cir.getReturnValue(), times.crossbowChargeTicks()));
    }

    /**
     * Minecraft 1.21.4 and earlier only load a crossbow when the player lets go; 1.21.5 and later
     * load it as soon as it is charged. Load it as soon as it is charged on every version, so a
     * player sees it loaded at the configured time. On 1.21.5 and later vanilla has already done
     * it by now and this does nothing.
     */
    @Inject(method = "onUseTick", at = @At("TAIL"))
    private void swiftstring$loadWhenCharged(Level level, LivingEntity entity, ItemStack stack, int ticksRemaining, CallbackInfo ci) {
        if (level.isClientSide() || !(entity instanceof Player) || CrossbowItem.isCharged(stack)) {
            return;
        }
        if (SwiftstringRuntime.serverTimes().crossbowChargeTicks() == DrawMath.VANILLA_CROSSBOW_CHARGE_TICKS) {
            return;
        }
        int held = stack.getUseDuration(entity) - ticksRemaining;
        if (held < CrossbowItem.getChargeDuration(stack, entity)) {
            return;
        }
        if (CrossbowItemAccessor.swiftstring$tryLoadProjectiles(entity, stack)) {
            // Same sound and pitch as vanilla's "crossbow loaded" (Quick Charge has its own sound).
            EnchantmentHelper.pickHighestLevel(stack, EnchantmentEffectComponents.CROSSBOW_CHARGING_SOUNDS)
                    .map(CrossbowItem.ChargingSounds::end)
                    .orElse(Optional.of(SoundEvents.CROSSBOW_LOADING_END))
                    .ifPresent(sound -> level.playSound(
                    null, entity.getX(), entity.getY(), entity.getZ(), sound.value(), entity.getSoundSource(),
                    1.0F, 1.0F / (level.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F));
        }
    }
}
