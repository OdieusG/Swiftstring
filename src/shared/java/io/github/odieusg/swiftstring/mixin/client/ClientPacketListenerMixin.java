package io.github.odieusg.swiftstring.mixin.client;

import io.github.odieusg.swiftstring.SwiftstringRuntime;
import io.github.odieusg.swiftstring.core.DrawTimes;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client side: every new server starts out vanilla, so a server without Swiftstring never gets
 * another server's faster animations. A Swiftstring server's times arrive right after this.
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void swiftstring$resetDrawTimes(ClientboundLoginPacket packet, CallbackInfo ci) {
        SwiftstringRuntime.setClientTimes(DrawTimes.VANILLA);
    }
}
