package dev.xclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class BrightnessSettingsScreen extends Screen {
    private final XClientConfig config;
    private final Screen parent;
    private boolean waitingForKey;
    private boolean draggingSlider;
    private int sliderX;
    private int sliderY;
    private int sliderWidth = 226;

    public BrightnessSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Brightness Settings"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 120;
        int y = height / 2 - 102;
        sliderX = width / 2 - sliderWidth / 2;
        sliderY = y + 66;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Activation: " + (config.brightnessToggleMode ? "Toggle" : "Hold")),
            button -> {
                config.brightnessToggleMode = !config.brightnessToggleMode;
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 111, 240, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal(waitingForKey ? "Press a key..." : "Change key: " + XClient.getBrightnessKeyName()),
            button -> {
                waitingForKey = true;
                clearAndInit();
            }
        ).dimensions(x, y + 136, 240, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Set key to None"),
            button -> {
                XClient.setBrightnessKeyCode(GLFW.GLFW_KEY_UNKNOWN);
                clearAndInit();
            }
        ).dimensions(x, y + 161, 240, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Reset brightness and key"),
            button -> {
                config.brightnessLevel = 100;
                config.brightnessToggleMode = true;
                XClient.setBrightnessKeyCode(GLFW.GLFW_KEY_B);
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 186, 240, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(x, y + 207, 240, 20).build());
    }

    private void setLevelFromMouse(double mouseX) {
        double progress = (mouseX - sliderX) / (double) sliderWidth;
        config.brightnessLevel = (int) Math.round(Math.max(0.0, Math.min(1.0, progress)) * 100.0);
        config.save();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int panelX = width / 2 - 145;
        int panelY = height / 2 - 112;
        context.fill(panelX, panelY, panelX + 290, panelY + 260, 0xF0141924);
        context.fill(panelX, panelY, panelX + 290, panelY + 32, 0xFF202B3B);
        context.fill(panelX, panelY + 31, panelX + 290, panelY + 33, 0xFF79B8FF);
        context.drawCenteredTextWithShadow(textRenderer, "BRIGHTNESS SETTINGS", width / 2, panelY + 11, 0xFFFFFFFF);

        context.drawText(textRenderer, "Brightness level", panelX + 22, panelY + 48, 0xFFE5ECF5, true);
        context.drawText(textRenderer, config.brightnessLevel + "%", panelX + 245, panelY + 48, 0xFF8CC8FF, true);

        int trackY = panelY + 76;
        context.fill(sliderX, trackY, sliderX + sliderWidth, trackY + 7, 0xFF3A4556);
        int filled = sliderWidth * config.brightnessLevel / 100;
        context.fill(sliderX, trackY, sliderX + filled, trackY + 7, 0xFF79B8FF);
        int knobX = sliderX + filled;
        context.fill(knobX - 4, trackY - 4, knobX + 5, trackY + 11, 0xFFFFFFFF);
        context.drawText(textRenderer, "Vanilla light" , sliderX, trackY + 15, 0xFF9EADC2, false);
        context.drawText(textRenderer, "Fullbright", sliderX + sliderWidth - 55, trackY + 15, 0xFF9EADC2, false);

        String status = XClient.isBrightnessActive() ? "ACTIVE" : "INACTIVE";
        int statusColor = XClient.isBrightnessActive() ? 0xFF75E0A8 : 0xFF9AA6B8;
        context.drawCenteredTextWithShadow(textRenderer, "Status: " + status, width / 2, panelY + 101, statusColor);
        if (waitingForKey) {
            context.drawCenteredTextWithShadow(textRenderer, "Press a keyboard key (Esc cancels)", width / 2, panelY + 244, 0xFFFFD166);
        } else {
            context.drawCenteredTextWithShadow(textRenderer, "Backspace or Set key to None unbinds it", width / 2, panelY + 244, 0xFF9EADC2);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button == 0 && mouseX >= sliderX - 5 && mouseX <= sliderX + sliderWidth + 5
                && mouseY >= sliderY - 4 && mouseY <= sliderY + 16) {
            draggingSlider = true;
            setLevelFromMouse(mouseX);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingSlider && button == 0) {
            setLevelFromMouse(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingSlider && button == 0) {
            draggingSlider = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                waitingForKey = false;
                clearAndInit();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                XClient.setBrightnessKeyCode(GLFW.GLFW_KEY_UNKNOWN);
            } else {
                XClient.setBrightnessKeyCode(keyCode);
            }
            waitingForKey = false;
            clearAndInit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
