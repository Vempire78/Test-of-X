package dev.xclient.mixin;

import dev.xclient.XClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class ZoomFovMixin {
    @Unique
    private static double xclient$zoomFactor = 1.0;

    @Unique
    private static long xclient$lastUpdateNanos = 0L;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void xclient$smoothZoom(
            Camera camera,
            float tickProgress,
            boolean changingFov,
            CallbackInfoReturnable<Float> cir) {

        float vanillaFov = cir.getReturnValue();
        long now = System.nanoTime();

        double deltaSeconds = xclient$lastUpdateNanos == 0L
                ? 0.0
                : (now - xclient$lastUpdateNanos) / 1_000_000_000.0;
        xclient$lastUpdateNanos = now;
        deltaSeconds = Math.max(0.0, Math.min(deltaSeconds, 0.05));

        double targetFactor = 1.0;
        if (XClient.isZoomRequested()) {
            double multiplier = Math.max(2.0, Math.min(6.0, XClient.getZoomMultiplier()));
            targetFactor = 1.0 / multiplier;
        }

        // Smooth, frame-rate-independent easing in and out.
        double blend = 1.0 - Math.exp(-deltaSeconds * 13.0);
        xclient$zoomFactor += (targetFactor - xclient$zoomFactor) * blend;

        if (Math.abs(xclient$zoomFactor - targetFactor) < 0.0005) {
            xclient$zoomFactor = targetFactor;
        }

        cir.setReturnValue((float) (vanillaFov * xclient$zoomFactor));
    }
}
