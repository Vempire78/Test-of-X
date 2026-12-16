package dev.xclient.rescale.mixin;

import dev.xclient.rescale.RescaleSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Changes the aspect ratio of the 3D view. The vanilla projection uses the window's
 * ratio. Scaling its horizontal element by (window ratio / wanted ratio) gives
 * exactly the same picture as building the projection with the wanted ratio.
 * Idea: Rescale by TCD1234. Independent implementation for XClient.
 */
@Mixin(GameRenderer.class)
public abstract class RescaleGameRendererMixin {

    @Inject(
        method = "getBasicProjectionMatrix(F)Lorg/joml/Matrix4f;",
        at = @At("RETURN")
    )
    private void xclient$rescaleProjection(float fovDegrees, CallbackInfoReturnable<Matrix4f> cir) {
        if (!RescaleSettings.enabled) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        float windowRatio = (float) client.getWindow().getFramebufferWidth()
            / (float) client.getWindow().getFramebufferHeight();
        float wantedRatio = RescaleSettings.effectiveRatio();
        if (windowRatio <= 0.0F || wantedRatio <= 0.0F) {
            return;
        }
        Matrix4f projection = cir.getReturnValue();
        projection.m00(projection.m00() * windowRatio / wantedRatio);
    }
      }
