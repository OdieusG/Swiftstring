package io.github.odieusg.swiftstring.mixin;

import io.github.odieusg.swiftstring.CrossbowPull;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Safety net: every tick, the hidden crossbow enchantment comes off anything not being charged. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void swiftstring$stripIdleCrossbows(CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        CrossbowPull.stripAllBut(self, self.isUsingItem() ? self.getUseItem() : ItemStack.EMPTY);
    }
}
