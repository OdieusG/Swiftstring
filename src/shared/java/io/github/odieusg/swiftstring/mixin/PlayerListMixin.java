package io.github.odieusg.swiftstring.mixin;

import io.github.odieusg.swiftstring.draw.DrawEnchantments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Saved player data never holds the hidden enchantment (a draw in progress gets it back next tick). */
@Mixin(PlayerList.class)
abstract class PlayerListMixin {
    @Inject(method = "save", at = @At("HEAD"))
    private void swiftstring$beforeSave(ServerPlayer player, CallbackInfo ci) {
        DrawEnchantments.stripAll(player);
    }

    @Inject(method = "remove", at = @At("HEAD"))
    private void swiftstring$beforeLeave(ServerPlayer player, CallbackInfo ci) {
        DrawEnchantments.stripAll(player);
    }
}
