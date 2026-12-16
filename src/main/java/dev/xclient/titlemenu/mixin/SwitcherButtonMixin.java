package dev.xclient.titlemenu.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a "Switcher" button to the main (title) screen, on the right side of the Mods button.
 * Clicking it opens the In-Game Account Switcher screen (built into the XClient jar).
 * Same technique as the X button: drawn in render(), click detected by edge detection.
 */
@Mixin(Screen.class)
public abstract class SwitcherButtonMixin {

    @Unique
    private static final Logger XCS_LOGGER = LoggerFactory.getLogger("XClient Switcher");

    @Unique
    private static final int XCS_WIDTH = 70;

    @Unique
    private static final int XCS_HEIGHT = 20;

    /** 0 = not checked yet, 1 = Switcher classes are in the jar, -1 = missing. */
    @Unique
    private static int xcs$state;

    @Unique
    private static boolean xcs$wasDown;

    @Unique
    private static boolean xcs$armed;

    @Unique
    private static Object xcs$lastScreen;

    @Inject(method = "render", at = @At("TAIL"))
    private void xcs$renderSwitcher(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Object self = this;
        if (!(self instanceof TitleScreen)) {
            return;
        }
        if (!xcs$available()) {
            return;
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        Screen screen = (Screen) self;

        // New title screen instance: wait for the mouse to be released once before accepting clicks.
        if (xcs$lastScreen != self) {
            xcs$lastScreen = self;
            xcs$armed = false;
        }

        int[] b = xcs$bounds(screen, mc);
        int x = b[0];
        int y = b[1];
        int w = b[2];
        int h = b[3];
        boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;

        // Vanilla-like gray button.
        context.fill(x, y, x + w, y + h, 0xFF000000);
        context.fill(x + 1, y + 1, x + w - 1, y + h - 1, hovered ? 0xFF8B8B8B : 0xFF6F6F6F);
        context.fill(x + 1, y + 1, x + w - 1, y + 2, hovered ? 0xFFB5B5B5 : 0xFFA0A0A0);
        context.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, hovered ? 0xFF555555 : 0xFF3C3C3C);
        String label = "Switcher";
        int tw = mc.textRenderer.getWidth(label);
        context.drawText(mc.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2, hovered ? 0xFFFFFFA0 : 0xFFFFFFFF, true);

        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT)
            == GLFW.GLFW_PRESS;
        if (!down) {
            xcs$armed = true;
        }
        if (down && xcs$armed && !xcs$wasDown && hovered) {
            mc.execute(() -> xcs$open(mc, screen));
        }
        xcs$wasDown = down;
    }

    @Unique
    private static boolean xcs$available() {
        if (xcs$state == 0) {
            try {
                Class.forName("ru.vidtu.ias.screen.AccountScreen");
                xcs$state = 1;
            } catch (Throwable t) {
                XCS_LOGGER.error("Account switcher classes are missing from the jar", t);
                xcs$state = -1;
            }
        }
        return xcs$state > 0;
    }

    /** Finds the Mods button and returns {x, y, width, height} for the Switcher button next to it. */
    @Unique
    private static int[] xcs$bounds(Screen screen, MinecraftClient mc) {
        String modsText = Text.translatable("modmenu.title").getString();
        String realmsText = Text.translatable("menu.online").getString();
        ClickableWidget anchor = null;
        ClickableWidget realms = null;
        for (Element element : screen.children()) {
            if (!(element instanceof ClickableWidget widget)) {
                continue;
            }
            String text = widget.getMessage().getString();
            if (widget.getClass().getName().startsWith("com.terraformersmc.modmenu")
                || (widget.getWidth() >= 100 && text.equals(modsText))) {
                anchor = widget;
            } else if (widget.getWidth() >= 100 && text.equals(realmsText)) {
                realms = widget;
            }
        }
        if (anchor == null) {
            anchor = realms;
        }

        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        if (anchor == null) {
            // Mods button not found: use the usual place of the 4th main button.
            return new int[] {sw / 2 + 104, sh / 4 + 48 + 72, XCS_WIDTH, XCS_HEIGHT};
        }
        int x = anchor.getX() + anchor.getWidth() + 4;
        if (x + XCS_WIDTH > sw - 2) {
            x = Math.max(2, anchor.getX() - 4 - XCS_WIDTH);
        }
        return new int[] {x, anchor.getY(), XCS_WIDTH, anchor.getHeight()};
    }

    @Unique
    private static void xcs$open(MinecraftClient mc, Screen parent) {
        try {
            Class<?> type = Class.forName("ru.vidtu.ias.screen.AccountScreen");
            Screen target = (Screen) type.getConstructor(Screen.class).newInstance(parent);
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            mc.setScreen(target);
        } catch (Throwable t) {
            XCS_LOGGER.error("Unable to open the account switcher screen", t);
        }
    }
}
