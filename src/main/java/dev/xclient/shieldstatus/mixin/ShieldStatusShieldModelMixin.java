package dev.xclient.shieldstatus.mixin;

import dev.xclient.shieldstatus.ShieldStatusRender;
import net.minecraft.client.model.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.render.entity.model.ShieldEntityModel")
public abstract class ShieldStatusShieldModelMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void xclient$shieldStatusCapture(ModelPart root, CallbackInfo ci) {
        ShieldStatusRender.captureParts(root);
    }
}