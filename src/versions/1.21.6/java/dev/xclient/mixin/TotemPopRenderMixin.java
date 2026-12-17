package dev.xclient.mixin;

import dev.xclient.XClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/**
 * Minecraft 1.21.6 version: the animation code moved from GameRenderer to InGameOverlayRenderer.
 * Every injector here has require = 0, so if a number in Minecraft's code is not found the
 * matching tweak is skipped instead of stopping the game.
 */
@Mixin(InGameOverlayRenderer.class)
public abstract class TotemPopRenderMixin {
    @ModifyConstant(method = "renderFloatingItem", constant = @Constant(intValue = 40), require = 0)
    private int xclient$animationDurationTicks(int vanilla) {
        return XClient.isTotemTweaksEnabled() ? XClient.totemConfig().animationSpeed : vanilla;
    }

    @ModifyConstant(method = "renderFloatingItem", constant = @Constant(floatValue = 40.0F), require = 0)
    private float xclient$animationDurationProgress(float vanilla) {
        return XClient.isTotemTweaksEnabled() ? XClient.totemConfig().animationSpeed : vanilla;
    }

    @ModifyConstant(method = "renderFloatingItem", constant = {
        @Constant(floatValue = 900.0F),
        @Constant(floatValue = 6.0F)
    }, require = 0)
    private float xclient$rotation(float vanilla) {
        return XClient.isTotemTweaksEnabled() && XClient.totemConfig().disableRotations ? 0.0F : vanilla;
    }

    /**
     * Pop size. The "static size" option is not ported to 1.21.6 yet: the size numbers of the new
     * 3D animation are not known, so only the size multiplier is applied.
     */
    @ModifyArgs(
        method = "renderFloatingItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"
        ),
        require = 0
    )
    private void xclient$popSize(Args args) {
        if (!XClient.isTotemTweaksEnabled()) return;

        var config = XClient.totemConfig();
        float x = args.get(0);
        float y = args.get(1);
        float z = args.get(2);

        args.set(0, x * config.popSize);
        args.set(1, y * config.popSize);
        args.set(2, z * config.popSize);
    }
}
