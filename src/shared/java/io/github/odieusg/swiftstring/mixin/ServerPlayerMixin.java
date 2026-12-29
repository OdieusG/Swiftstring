package io.github.odieusg.swiftstring.mixin;

import io.github.odieusg.swiftstring.CrossbowPull;
import io.github.odieusg.swiftstring.SwiftstringRuntime;
import io.github.odieusg.swiftstring.core.SwiftSettings;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Every tick: rapid fire (crossbow_hold_to_fire) and the safety net that takes the hidden crossbow
 * enchantment off anything not being charged.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void swiftstring$stripIdleCrossbows(CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        SwiftSettings settings = SwiftstringRuntime.settings();
        if (settings != null && settings.enabled() && settings.crossbowHoldToFire() && self.isUsingItem()
                && self.getUseItem().getItem() instanceof CrossbowItem && CrossbowItem.isCharged(self.getUseItem())) {
            // Loaded while the button is still held: end the draw. The player's game sees the draw end,
            // and with the button still held it uses the crossbow again, which fires it the normal way
            // (ammo, Multishot and durability as in vanilla), then starts the next load.
            self.stopUsingItem();
        }
        CrossbowPull.stripAllBut(self, self.isUsingItem() ? self.getUseItem() : ItemStack.EMPTY);
    }
}
