package dev.xclient.mixin;

import dev.xclient.XClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(GameRenderer.class)
public abstract class TotemPopRenderMixin {
    @ModifyConstant(method = "renderFloatingItem", constant = @Constant(intValue = 40))
    private int xclient$animationDurationTicks(int vanilla) {
        return XClient.isTotemTweaksEnabled() ? XClient.totemConfig().animationSpeed : vanilla;
    }

    @ModifyConstant(method = "renderFloatingItem", constant = @Constant(floatValue = 40.0F))
    private float xclient$animationDurationProgress(float vanilla) {
        return XClient.isTotemTweaksEnabled() ? XClient.totemConfig().animationSpeed : vanilla;
    }

    @ModifyConstant(method = "renderFloatingItem", constant = {
        @Constant(floatValue = 900.0F),
        @Constant(floatValue = 6.0F)
    })
    private float xclient$rotation(float vanilla) {
        return XClient.isTotemTweaksEnabled() && XClient.totemConfig().disableRotations ? 0.0F : vanilla;
    }

    @ModifyArgs(
        method = "renderFloatingItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"
        )
    )
    private void xclient$popSize(Args args) {
        if (!XClient.isTotemTweaksEnabled()) return;

        var config = XClient.totemConfig();
        float x = args.get(0);
        float y = args.get(1);
        float z = args.get(2);

        if (config.staticSize) {
            x = Math.copySign(225.0F, x);
            y = Math.copySign(225.0F, y);
            z = Math.copySign(225.0F, z);
        }

        args.set(0, x * config.popSize);
        args.set(1, y * config.popSize);
        args.set(2, z * config.popSize);
    }
}
