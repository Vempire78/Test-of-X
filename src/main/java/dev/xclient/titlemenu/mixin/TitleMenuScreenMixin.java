package dev.xclient.titlemenu.mixin;

import dev.xclient.XClient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds an X button to the title screen and the pause (Escape) menu.
 * Clicks are detected in render(), so no mouse-handler method is hooked.
 * Clicking the button opens the XGui hub.
 */
@Mixin(Screen.class)
public abstract class TitleMenuScreenMixin {

    private static final int XC_BTN = 20;

    @Unique
    private static boolean xc$wasDown;

    private boolean xc$isTarget() {
        Object self = this;
        return self instanceof TitleScreen || self instanceof GameMenuScreen;
    }

    private int[] xc$bounds() {
        MinecraftClient mc = MinecraftClient.getInstance();
        int w = mc.getWindow().getScaledWidth();
        int h = mc.getWindow().getScaledHeight();
        Object self = this;
        if (self instanceof TitleScreen) {
            return new int[] {w / 2 - 124, h / 4 + 120, XC_BTN, XC_BTN};
        }
        return new int[] {w / 2 + 106, h / 4 + 96, XC_BTN, XC_BTN};
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void xc$renderXButton(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!xc$isTarget()) {
            return;
        }
        int[] b = xc$bounds();
        int x = b[0];
        int y = b[1];
        int s = b[2];
        boolean hovered = mouseX >= x && mouseX < x + s && mouseY >= y && mouseY < y + s;
        int white = 0xFFFFFFFF;
        context.fill(x, y, x + s, y + s, hovered ? 0xFF3A4556 : 0xAA141924);
        context.fill(x, y, x + s, y + 1, white);
        context.fill(x, y + s - 1, x + s, y + s, white);
        context.fill(x, y, x + 1, y + s, white);
        context.fill(x + s - 1, y, x + s, y + s, white);
        MinecraftClient mc = MinecraftClient.getInstance();
        int tw = mc.textRenderer.getWidth("X");
        context.drawText(mc.textRenderer, "X", x + (s - tw) / 2, y + 6, white, true);

        // Edge detection: open once per left-button press over the X box.
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT)
            == GLFW.GLFW_PRESS;
        if (down && !xc$wasDown && hovered) {
            mc.execute(() -> mc.setScreen(XClient.openGui()));
        }
        xc$wasDown = down;
    }
            }
