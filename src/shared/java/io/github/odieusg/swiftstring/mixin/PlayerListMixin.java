package io.github.odieusg.swiftstring.mixin;

import io.github.odieusg.swiftstring.CrossbowPull;
import io.github.odieusg.swiftstring.SwiftstringSync;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells each player who joins the current draw times (players without the mod ignore it). */
@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void swiftstring$sendDrawTimes(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
        SwiftstringSync.send(player);
    }

    /** A player who leaves mid-charge is saved without the hidden crossbow enchantment. */
    @Inject(method = "remove", at = @At("HEAD"))
    private void swiftstring$stripOnLeave(ServerPlayer player, CallbackInfo ci) {
        CrossbowPull.stripAllBut(player, ItemStack.EMPTY);
    }
}
