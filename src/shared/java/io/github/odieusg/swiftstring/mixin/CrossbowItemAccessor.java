package io.github.odieusg.swiftstring.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CrossbowItem.class)
public interface CrossbowItemAccessor {
    @Invoker("tryLoadProjectiles")
    static boolean swiftstring$tryLoadProjectiles(LivingEntity shooter, ItemStack crossbow) {
        throw new AssertionError();
    }
}
