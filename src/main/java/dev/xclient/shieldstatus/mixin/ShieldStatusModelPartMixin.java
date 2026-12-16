package dev.xclient.shieldstatus.mixin;

import dev.xclient.shieldstatus.ShieldStatusRender;
import dev.xclient.shieldstatus.ShieldStatusSettings;
import net.minecraft.client.model.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ModelPart.class)
public abstract class ShieldStatusModelPartMixin {

    @ModifyVariable(
        method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 2
    )
    private int xclient$shieldStatusTint(int color) {
        // Cheap checks first: this method runs for every model part in the game.
        if (!ShieldStatusSettings.enabled || color != -1) {
            return color;
        }
        if (!ShieldStatusRender.isShieldPart((ModelPart) (Object) this)) {
            return color;
        }
        int tint = ShieldStatusRender.tintColor();
        return tint == ShieldStatusRender.NO_TINT ? color : tint;
    }
}
