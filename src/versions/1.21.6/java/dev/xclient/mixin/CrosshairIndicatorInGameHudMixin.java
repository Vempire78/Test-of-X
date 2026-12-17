package dev.xclient.crosshair.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.xclient.crosshair.CrosshairIndicatorRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft 1.21.6 version: GUI sprites are drawn with a RenderPipeline instead of a RenderLayer function. */
@Mixin(InGameHud.class)
public abstract class CrosshairIndicatorInGameHudMixin {

    /** Draws the indicator after the vanilla crosshair. */
    @Inject(
        method = "renderCrosshair(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
        at = @At("TAIL")
    )
    private void xclient$crosshairIndicator(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        CrosshairIndicatorRenderer.render(context);
    }

    /** The first sprite drawn there is the vanilla plus: skip it while the JoZo reticle is shown. */
    @Redirect(
        method = "renderCrosshair(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V",
            ordinal = 0
        )
    )
    private void xclient$hideVanillaPlus(DrawContext context, RenderPipeline pipeline,
            Identifier sprite, int x, int y, int width, int height) {
        if (CrosshairIndicatorRenderer.hidesVanillaCrosshair()) {
            return;
        }
        context.drawGuiTexture(pipeline, sprite, x, y, width, height);
    }
}
