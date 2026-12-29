package io.github.odieusg.swiftstring.mixin;

import io.github.odieusg.swiftstring.draw.DrawEnchantments;
import io.github.odieusg.swiftstring.draw.DrawSpeed;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Speeds up the draw count of bows and crossbows, and readies the hidden enchantment when a draw starts. */
@Mixin(LivingEntity.class)
abstract class LivingEntityDrawMixin {
    @Shadow
    protected int useItemRemaining;

    @Unique
    private final float[] swiftstring$carry = new float[1];

    /** Use duration seen last tick; on Minecraft 1.21.1 to 1.21.4 a crossbow's depends on its charge time. */
    @Unique
    private int swiftstring$lastDuration;

    @Inject(method = "startUsingItem", at = @At("HEAD"))
    private void swiftstring$startDraw(InteractionHand hand, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        swiftstring$carry[0] = 0F;
        swiftstring$lastDuration = 0;
        if (self instanceof ServerPlayer player && !self.isUsingItem()) {
            ItemStack stack = self.getItemInHand(hand);
            if (stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem) {
                DrawEnchantments.prepare(player, stack);
            }
        }
    }

    @Inject(method = "updateUsingItem", at = @At("RETURN"))
    private void swiftstring$speedUp(ItemStack stack, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.isUsingItem()) {
            swiftstring$lastDuration = 0;
            return;
        }
        // The charge enchantment can arrive (or leave) mid-draw. Where the use duration follows the charge
        // time, shift the remaining ticks with it so the ticks already drawn still count.
        int duration = stack.getUseDuration(self);
        if (swiftstring$lastDuration > 0 && duration != swiftstring$lastDuration) {
            useItemRemaining += duration - swiftstring$lastDuration;
        }
        swiftstring$lastDuration = duration;
        if (useItemRemaining <= 1) {
            return;
        }
        int extra = DrawSpeed.extraTicks(self, stack, swiftstring$carry);
        if (extra != 0) {
            useItemRemaining = Math.max(1, Math.min(duration, useItemRemaining - extra));
        }
    }
}
