package dev.xclient.compat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

/**
 * The few GUI drawing calls that changed between Minecraft versions.
 * This is the Minecraft 1.21.5 version. Other versions replace this file
 * from src/versions/<version>/java/dev/xclient/compat/GuiCompat.java.
 */
public final class GuiCompat {
    private GuiCompat() {}

    /** Draws a whole or partial texture (same arguments as DrawContext.drawTexture). */
    public static void drawTexture(DrawContext context, Identifier texture, int x, int y,
            float u, float v, int width, int height,
            int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
        context.drawTexture(
            RenderLayer::getGuiTextured,
            texture,
            x, y,
            u, v,
            width, height,
            regionWidth, regionHeight,
            textureWidth, textureHeight
        );
    }

    /** Draws the icon of a status effect (uses the active resource pack's effect textures). */
    public static void drawEffectIcon(DrawContext context, MinecraftClient client,
            RegistryEntry<StatusEffect> effect, int x, int y, int width, int height) {
        Sprite sprite = client.getStatusEffectSpriteManager().getSprite(effect);
        context.drawSpriteStretched(RenderLayer::getGuiTextured, sprite, x, y, width, height);
    }
}
