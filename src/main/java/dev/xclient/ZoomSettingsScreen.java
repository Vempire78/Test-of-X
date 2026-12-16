package dev.xclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class ZoomSettingsScreen extends Screen {
    private final XClientConfig config;
    private final Screen parent;
    private boolean waitingForKey;

    public ZoomSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Zoom Settings"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 115;
        int y = height / 2 - 55;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Zoom level: " + String.format("%.1fx", config.zoomMultiplier)),
            button -> {
                double[] levels = {2.0, 2.5, 3.0, 3.5, 4.0, 5.0, 6.0};
                int next = 0;
                for (int i = 0; i < levels.length; i++) {
                    if (Math.abs(levels[i] - config.zoomMultiplier) < 0.01) {
                        next = (i + 1) % levels.length;
                        break;
                    }
                }
                config.zoomMultiplier = levels[next];
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Activation: " + (config.zoomToggleMode ? "Toggle" : "Hold")),
            button -> {
                config.zoomToggleMode = !config.zoomToggleMode;
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 25, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal(waitingForKey ? "Press any key..." : "Change key: " + XClient.getZoomKeyName()),
            button -> {
                waitingForKey = true;
                clearAndInit();
            }
        ).dimensions(x, y + 50, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Reset key to C"),
            button -> {
                waitingForKey = false;
                XClient.setZoomKeyCode(GLFW.GLFW_KEY_C);
                clearAndInit();
            }
        ).dimensions(x, y + 75, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(x, y + 105, 230, 20).build());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                waitingForKey = false;
                clearAndInit();
                return true;
            }
            XClient.setZoomKeyCode(keyCode);
            waitingForKey = false;
            clearAndInit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
            textRenderer, "ZOOM CONFIGURATION", width / 2, height / 2 - 88, 0xFF8CC8FF
        );
        if (waitingForKey) {
            context.drawCenteredTextWithShadow(
                textRenderer, "Press a keyboard key to bind Zoom (Esc cancels)",
                width / 2, height / 2 + 105, 0xFFFFD166
            );
        } else {
            context.drawCenteredTextWithShadow(
                textRenderer, "Keybind is saved automatically",
                width / 2, height / 2 + 105, 0xFFB8BBC7
            );
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
