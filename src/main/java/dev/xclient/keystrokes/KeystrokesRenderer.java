package dev.xclient.keystrokes;

import dev.xclient.XClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;

/**
 * Draws the Keystrokes grid: W / A S D, optional LMB / RMB row and space bar.
 * Keys are dark boxes that turn bright while pressed. Uses only DrawContext
 * fill and drawText, the same calls the rest of XClient already uses.
 */
public final class KeystrokesRenderer {

    private KeystrokesRenderer() {}

    public static void render(DrawContext context, MinecraftClient mc, XClientConfig config) {
        GameOptions options = mc.options;
        if (options == null) return;

        int s = KeystrokesSettings.keySize;
        int g = KeystrokesSettings.gap;
        int step = s + g;
        int x = config.keysX;
        int y = config.keysY;

        // Top row: W above S
        key(context, mc, "W", options.forwardKey, x + step, y, s, s);
        // Middle row: A S D
        key(context, mc, "A", options.leftKey, x, y + step, s, s);
        key(context, mc, "S", options.backKey, x + step, y + step, s, s);
        key(context, mc, "D", options.rightKey, x + 2 * step, y + step, s, s);

        int wide = 3 * s + 2 * g;
        int row = 2;

        if (KeystrokesSettings.showMouse) {
            int mouseY = y + row * step;
            int half = (wide - g) / 2;
            key(context, mc, "LMB", options.attackKey, x, mouseY, half, s);
            key(context, mc, "RMB", options.useKey, x + half + g, mouseY, wide - half - g, s);
            row++;
        }

        if (KeystrokesSettings.showSpace) {
            int spaceY = y + row * step;
            key(context, mc, "SPACE", options.jumpKey, x, spaceY, wide, s);
        }
    }

    private static void key(DrawContext context, MinecraftClient mc, String label,
                            KeyBinding binding, int x, int y, int w, int h) {
        boolean pressed = binding.isPressed();

        int background = pressed ? KeystrokesSettings.pressedColor() : KeystrokesSettings.bgColor();
        if ((background >>> 24) != 0) {
            context.fill(x, y, x + w, y + h, background);
        }

        int textColor = pressed ? 0xFF000000 : 0xFFFFFFFF;
        int textX = x + (w - mc.textRenderer.getWidth(label)) / 2;
        int textY = y + (h - 8) / 2;
        context.drawText(mc.textRenderer, Text.literal(label), textX, textY, textColor, false);
    }
}
