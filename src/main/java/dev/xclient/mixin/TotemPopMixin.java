package dev.xclient.mixin;

import dev.xclient.XClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class TotemPopMixin {
    @Shadow private int floatingItemTimeLeft;
    @Shadow private float floatingItemWidth;
    @Shadow private float floatingItemHeight;

    @Inject(method = "showFloatingItem", at = @At("TAIL"))
    private void xclient$applyTotemPopSettings(ItemStack item, CallbackInfo ci) {
        if (!XClient.isTotemTweaksEnabled() || !item.isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        var config = XClient.totemConfig();
        floatingItemTimeLeft = config.popAnimation ? config.animationSpeed : 0;

        if (config.lockRotationPosition) {
            floatingItemWidth = 0.0F;
            floatingItemHeight = 0.0F;
        }
    }
}
