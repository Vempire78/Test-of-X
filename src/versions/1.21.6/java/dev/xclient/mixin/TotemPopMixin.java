package dev.xclient.mixin;

import dev.xclient.XClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft 1.21.6 version: the floating item moved from GameRenderer to InGameOverlayRenderer. */
@Mixin(InGameOverlayRenderer.class)
public abstract class TotemPopMixin {
    @Shadow private int floatingItemTimer;
    @Shadow private float floatingItemOffsetX;
    @Shadow private float floatingItemOffsetY;

    @Inject(method = "setFloatingItem", at = @At("TAIL"))
    private void xclient$applyTotemPopSettings(ItemStack item, Random random, CallbackInfo ci) {
        if (!XClient.isTotemTweaksEnabled() || !item.isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        var config = XClient.totemConfig();
        floatingItemTimer = config.popAnimation ? config.animationSpeed : 0;

        if (config.lockRotationPosition) {
            floatingItemOffsetX = 0.0F;
            floatingItemOffsetY = 0.0F;
        }
    }
}
