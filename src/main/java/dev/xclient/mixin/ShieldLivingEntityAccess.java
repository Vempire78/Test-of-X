package dev.xclient.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface ShieldLivingEntityAccess {
    @Accessor("activeItemStack")
    ItemStack xclient$getActiveItemStack();

    @Accessor("activeItemStack")
    void xclient$setActiveItemStack(ItemStack stack);

    @Accessor("itemUseTimeLeft")
    void xclient$setItemUseTimeLeft(int ticks);
}
