package dev.xclient.compat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

/**
 * The few GUI drawing calls that changed between Minecraft versions.
 * This is the Minecraft 1.21.6 version (replaces the 1.21.5 file of the same path).
 */
public final class GuiCompat {
    private GuiCompat() {}

    /** Draws a whole or partial texture (same arguments as DrawContext.drawTexture). */
    public static void drawTexture(DrawContext context, Identifier texture, int x, int y,
            float u, float v, int width, int height,
            int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
        context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            texture,
            x, y,
            u, v,
            width, height,
            regionWidth, regionHeight,
            textureWidth, textureHeight
        );
    }

    /**
     * Draws the icon of a status effect. In 1.21.6 the effect icons are sprites
     * named "mob_effect/<name>" inside the GUI atlas, so resource packs still work.
     */
    public static void drawEffectIcon(DrawContext context, MinecraftClient client,
            RegistryEntry<StatusEffect> effect, int x, int y, int width, int height) {
        Identifier id = effect.getKey()
            .map(key -> Identifier.of(key.getValue().getNamespace(), "mob_effect/" + key.getValue().getPath()))
            .orElse(null);
        if (id == null) {
            return;
        }
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, id, x, y, width, height);
    }
}
