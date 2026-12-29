package io.github.odieusg.swiftstring.mixin;

import io.github.odieusg.swiftstring.draw.DrawEnchantments;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

/** Keeps the hidden draw enchantments on drawn items only, once per server tick. */
@Mixin(MinecraftServer.class)
abstract class MinecraftServerTickMixin {
    @Inject(method = "tickServer", at = @At("TAIL"))
    private void swiftstring$tick(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        DrawEnchantments.tick((MinecraftServer) (Object) this);
    }
}
