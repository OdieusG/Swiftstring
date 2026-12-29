package io.github.odieusg.swiftstring.mixin;

import io.github.odieusg.swiftstring.CrossbowPull;
import io.github.odieusg.swiftstring.SwiftstringRuntime;
import io.github.odieusg.swiftstring.core.DrawMath;
import io.github.odieusg.swiftstring.core.DrawTimes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Faster bow draw. Everything that measures how far a player's bow is drawn reads
 * getUseItemRemainingTicks: the arrow's power when it is let go (server), and on a client the
 * pulled-back bow model, the first-person bow and the zoom. Making a player's bow look further
 * along than it is speeds all of them up together. Server code uses the server's settings;
 * client code uses what the server sent (vanilla when it sent nothing). Mobs only when affect_mobs is on.
 *
 * <p>Also puts the hidden crossbow enchantment on when a player starts charging a crossbow, and
 * takes it off when they stop.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "startUsingItem", at = @At("HEAD"))
    private void swiftstring$startDraw(InteractionHand hand, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof ServerPlayer player && !self.isUsingItem()) {
            ItemStack stack = self.getItemInHand(hand);
            if (stack.getItem() instanceof CrossbowItem) {
                CrossbowPull.prepare(player, stack);
            }
        }
    }

    @Inject(method = "stopUsingItem", at = @At("HEAD"))
    private void swiftstring$endDraw(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof ServerPlayer) {
            CrossbowPull.strip(self.getUseItem());
        }
    }

    @Inject(method = "getUseItemRemainingTicks", at = @At("RETURN"), cancellable = true)
    private void swiftstring$fasterBowDraw(CallbackInfoReturnable<Integer> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        ItemStack using = self.getUseItem();
        if (using.isEmpty() || !(using.getItem() instanceof BowItem)) {
            return;
        }
        DrawTimes times = SwiftstringRuntime.times(self.level().isClientSide());
        if (!times.appliesTo(self instanceof Player) || times.bowDrawTicks() == DrawMath.VANILLA_BOW_DRAW_TICKS) {
            return;
        }
        int remaining = cir.getReturnValue();
        int duration = using.getUseDuration(self);
        int held = duration - remaining;
        if (held <= 0) {
            return;
        }
        int scaled = Math.min(duration, DrawMath.scaledBowTicks(held, times.bowDrawTicks()));
        cir.setReturnValue(duration - scaled);
    }
}
