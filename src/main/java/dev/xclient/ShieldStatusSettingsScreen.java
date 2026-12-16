package dev.xclient;

import dev.xclient.shieldstatus.ShieldStatusSettings;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ShieldStatusSettingsScreen extends Screen {
    private static final String[] COLOR_NAMES = {
        "Green", "Red", "Yellow", "Blue", "Cyan", "Orange", "Purple", "Pink", "White"
    };
    private static final int[] COLOR_VALUES = {
        0x00FF00, 0xFF0000, 0xFFFF00, 0x3C78FF, 0x00FFFF, 0xFF8800, 0xB44CFF, 0xFF69B4, 0xFFFFFF
    };

    private final XClientConfig config;
    private final Screen parent;

    public ShieldStatusSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Shield Status"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 115;
        int y = Math.max(34, height / 2 - 62);

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Shown players: " + shownName()),
            button -> {
                ShieldStatusSettings.shownPlayers = ShieldStatusSettings.shownPlayers.next();
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Fade colours: " + (ShieldStatusSettings.interpolate ? "ON" : "OFF")),
            button -> {
                ShieldStatusSettings.interpolate = !ShieldStatusSettings.interpolate;
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 24, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Working shield colour: " + colorName(ShieldStatusSettings.enabledColor)),
            button -> {
                ShieldStatusSettings.enabledColor = nextColor(ShieldStatusSettings.enabledColor);
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 48, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Disabled shield colour: " + colorName(ShieldStatusSettings.disabledColor)),
            button -> {
                ShieldStatusSettings.disabledColor = nextColor(ShieldStatusSettings.disabledColor);
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 72, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Module keybind settings"),
            button -> client.setScreen(new ModuleKeybindSettingsScreen(config, this, "Shield Status"))
        ).dimensions(x, y + 100, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(x, y + 124, 230, 20).build());
    }

    private String shownName() {
        return switch (ShieldStatusSettings.shownPlayers) {
            case ALL -> "Everyone";
            case SELF_ONLY -> "Only me";
            case OTHERS_ONLY -> "Only others";
        };
    }

    private static String colorName(int rgb) {
        for (int i = 0; i < COLOR_VALUES.length; i++) {
            if (COLOR_VALUES[i] == (rgb & 0xFFFFFF)) {
                return COLOR_NAMES[i];
            }
        }
        return "Custom";
    }

    private static int nextColor(int rgb) {
        for (int i = 0; i < COLOR_VALUES.length; i++) {
            if (COLOR_VALUES[i] == (rgb & 0xFFFFFF)) {
                return COLOR_VALUES[(i + 1) % COLOR_VALUES.length];
            }
        }
        return COLOR_VALUES[0];
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int y = Math.max(34, height / 2 - 62);
        context.drawCenteredTextWithShadow(
            textRenderer, "SHIELD STATUS", width / 2, y - 22, 0xFF8CC8FF
        );
        context.drawCenteredTextWithShadow(
            textRenderer, "Working shield = first colour, axe-disabled shield = second colour.",
            width / 2, y + 152, 0xFFB8BBC7
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
