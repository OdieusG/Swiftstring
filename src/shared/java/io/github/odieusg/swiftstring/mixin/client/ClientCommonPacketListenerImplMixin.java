package io.github.odieusg.swiftstring.mixin.client;

import io.github.odieusg.swiftstring.SwiftstringRuntime;
import io.github.odieusg.swiftstring.SwiftstringSync;
import io.github.odieusg.swiftstring.core.DrawTimes;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.common.ClientboundCustomReportDetailsPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Client side: reads the draw times a Swiftstring server sends. */
@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin {
    @Inject(method = "handleCustomReportDetails", at = @At("TAIL"))
    private void swiftstring$readDrawTimes(ClientboundCustomReportDetailsPacket packet, CallbackInfo ci) {
        SwiftstringRuntime.setClientTimes(DrawTimes.decode(packet.details().get(SwiftstringSync.KEY)));
    }
}
