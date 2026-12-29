package io.github.odieusg.swiftstring.mixin;

import io.github.odieusg.swiftstring.compat.Compat;
import io.github.odieusg.swiftstring.draw.DrawEnchantments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A bow or crossbow dropped mid-draw (or on death) loses the hidden enchantment. */
@Mixin(ItemEntity.class)
abstract class ItemEntityMixin {
    @Inject(method = "setItem", at = @At("HEAD"))
    private void swiftstring$strip(ItemStack stack, CallbackInfo ci) {
        if (!Compat.isClientSide(((Entity) (Object) this).level())) {
            DrawEnchantments.strip(stack);
        }
    }
}
