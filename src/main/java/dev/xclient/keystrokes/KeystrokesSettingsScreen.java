package dev.xclient.keystrokes;

import dev.xclient.XClientConfig;
import dev.xclient.ModuleKeybindSettingsScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class KeystrokesSettingsScreen extends Screen {

    private final XClientConfig config;
    private final Screen parent;

    public KeystrokesSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Keystrokes"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 115;
        int y = Math.max(34, height / 2 - 90);
        int row = 0;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Mouse buttons (LMB/RMB): " + onOff(KeystrokesSettings.showMouse)),
            button -> {
                KeystrokesSettings.showMouse = !KeystrokesSettings.showMouse;
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Space bar: " + onOff(KeystrokesSettings.showSpace)),
            button -> {
                KeystrokesSettings.showSpace = !KeystrokesSettings.showSpace;
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Key size: " + KeystrokesSettings.keySize),
            button -> {
                KeystrokesSettings.keySize = nextInt(KeystrokesSettings.SIZES, KeystrokesSettings.keySize);
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Gap: " + KeystrokesSettings.gap),
            button -> {
                KeystrokesSettings.gap = (KeystrokesSettings.gap + 1) % 5;
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Background opacity: " + KeystrokesSettings.bgAlpha * 100 / 255 + "%"),
            button -> {
                KeystrokesSettings.bgAlpha = nextInt(KeystrokesSettings.BG_ALPHAS, KeystrokesSettings.bgAlpha);
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Pressed colour: " + pressedName()),
            button -> {
                KeystrokesSettings.pressedRgb = nextColor(KeystrokesSettings.pressedRgb);
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Module keybind settings"),
            button -> client.setScreen(new ModuleKeybindSettingsScreen(config, this, "Keystrokes"))
        ).dimensions(x, y + 24 * row + 8, 230, 20).build());
        row++;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(x, y + 24 * row + 8, 230, 20).build());
    }

    private static String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    private static int nextInt(int[] values, int current) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) {
                return values[(i + 1) % values.length];
            }
        }
        return values[0];
    }

    private static int nextColor(int rgb) {
        int[] colors = KeystrokesSettings.PRESSED_COLORS;
        for (int i = 0; i < colors.length; i++) {
            if (colors[i] == rgb) {
                return colors[(i + 1) % colors.length];
            }
        }
        return colors[0];
    }

    private static String pressedName() {
        int[] colors = KeystrokesSettings.PRESSED_COLORS;
        for (int i = 0; i < colors.length; i++) {
            if (colors[i] == KeystrokesSettings.pressedRgb) {
                return KeystrokesSettings.PRESSED_NAMES[i];
            }
        }
        return "Custom";
    }

    private void saveAndRefresh() {
        config.save();
        clearAndInit();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int y = Math.max(34, height / 2 - 90);
        context.drawCenteredTextWithShadow(textRenderer, "KEYSTROKES", width / 2, y - 22, 0xFF8CC8FF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
