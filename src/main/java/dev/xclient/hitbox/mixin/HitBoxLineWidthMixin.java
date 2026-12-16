package dev.xclient.hitbox.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.xclient.hitbox.HitBoxRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets HitBox pick its own line width while its batch is being drawn.
 * activeLineWidth is 0 at all other times, so vanilla lines are never affected.
 * Based on Combat Hitboxes+ by TrueWulf (Apache-2.0).
 */
@Mixin(RenderSystem.class)
public class HitBoxLineWidthMixin {
    @Inject(method = "getShaderLineWidth", at = @At("HEAD"), cancellable = true, remap = false)
    private static void xclient$hitboxLineWidth(CallbackInfoReturnable<Float> cir) {
        float width = HitBoxRenderer.activeLineWidth;
        if (width > 0F) {
            cir.setReturnValue(width);
        }
    }
}
