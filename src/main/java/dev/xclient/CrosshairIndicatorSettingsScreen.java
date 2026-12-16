package dev.xclient;

import java.util.function.IntConsumer;

import dev.xclient.crosshair.CrosshairIndicatorSettings;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/**
 * Settings for the crosshair indicator. The world stays visible, so the
 * crosshair in the middle of the screen is a live preview.
 * Based on Better Crosshair Indicator by szokk (MIT License, see LICENSE-CROSSHAIR-INDICATOR).
 */
public final class CrosshairIndicatorSettingsScreen extends Screen {
    private static final String[] CORNER_NAMES = {"Top Left", "Top Right", "Bottom Left", "Bottom Right"};
    private static final int COLUMN_WIDTH = 200;

    private final XClientConfig config;
    private final Screen parent;

    private int leftX;
    private int rightX;
    private int topY;

    public CrosshairIndicatorSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Crosshair Indicator"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        leftX = 8;
        rightX = Math.max(leftX + COLUMN_WIDTH + 8, width - COLUMN_WIDTH - 8);
        topY = 34;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Preset: " + CrosshairIndicatorSettings.preset.label),
            button -> {
                CrosshairIndicatorSettings.selectNextPreset();
                config.save();
                clearAndInit();
            }
        ).dimensions(leftX, topY, COLUMN_WIDTH, 18).build());

        int s = topY + 24;
        addDrawableChild(new ValueSlider(leftX, s, COLUMN_WIDTH, 18, "Red", 0, 255,
            CrosshairIndicatorSettings.red, v -> CrosshairIndicatorSettings.red = v));
        addDrawableChild(new ValueSlider(leftX, s + 21, COLUMN_WIDTH, 18, "Green", 0, 255,
            CrosshairIndicatorSettings.green, v -> CrosshairIndicatorSettings.green = v));
        addDrawableChild(new ValueSlider(leftX, s + 42, COLUMN_WIDTH, 18, "Blue", 0, 255,
            CrosshairIndicatorSettings.blue, v -> CrosshairIndicatorSettings.blue = v));
        addDrawableChild(new ValueSlider(leftX, s + 63, COLUMN_WIDTH, 18, "Alpha", 0, 255,
            CrosshairIndicatorSettings.alpha, v -> CrosshairIndicatorSettings.alpha = v));
        addDrawableChild(new ValueSlider(leftX, s + 84, COLUMN_WIDTH, 18, "Size", 1, 50,
            CrosshairIndicatorSettings.size, v -> CrosshairIndicatorSettings.size = v));

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Reset offsets"),
            button -> CrosshairIndicatorSettings.resetOffsets()
        ).dimensions(leftX, s + 110, COLUMN_WIDTH, 18).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Module keybind settings"),
            button -> client.setScreen(new ModuleKeybindSettingsScreen(config, this, "Crosshair Indicator"))
        ).dimensions(leftX, s + 132, COLUMN_WIDTH, 18).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(leftX, s + 154, COLUMN_WIDTH, 18).build());

        for (int corner = 0; corner < 4; corner++) {
            final int c = corner;
            int rowY = topY + 14 + corner * 22;
            addDrawableChild(smallButton("-", rightX + 74, rowY, () -> CrosshairIndicatorSettings.changeOffset(c, 0, -1)));
            addDrawableChild(smallButton("+", rightX + 114, rowY, () -> CrosshairIndicatorSettings.changeOffset(c, 0, 1)));
            addDrawableChild(smallButton("-", rightX + 142, rowY, () -> CrosshairIndicatorSettings.changeOffset(c, 1, -1)));
            addDrawableChild(smallButton("+", rightX + 182, rowY, () -> CrosshairIndicatorSettings.changeOffset(c, 1, 1)));
        }
    }

    private ButtonWidget smallButton(String label, int x, int y, Runnable action) {
        return ButtonWidget.builder(Text.literal(label), button -> action.run())
            .dimensions(x, y, 16, 18).build();
    }

    /** Keep the world visible so the crosshair preview can be seen. */
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Dark panels behind the controls so the text is easy to read.
        context.fill(leftX - 4, topY - 6, leftX + COLUMN_WIDTH + 4, topY + 206, 0xB0101520);
        context.fill(rightX - 4, topY - 6, rightX + COLUMN_WIDTH + 4, topY + 124, 0xB0101520);

        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(
            textRenderer, "CROSSHAIR INDICATOR", width / 2, 8, 0xFF8CC8FF
        );
        context.drawCenteredTextWithShadow(
            textRenderer, "The crosshair in the middle of the screen is a live preview.",
            width / 2, 20, 0xFFB8BBC7
        );

        context.drawTextWithShadow(textRenderer, "Corner offsets", rightX + 4, topY + 2, 0xFFB8BBC7);
        context.drawCenteredTextWithShadow(textRenderer, "X", rightX + 102, topY + 2, 0xFFB8BBC7);
        context.drawCenteredTextWithShadow(textRenderer, "Y", rightX + 170, topY + 2, 0xFFB8BBC7);

        for (int corner = 0; corner < 4; corner++) {
            int rowY = topY + 14 + corner * 22 + 5;
            context.drawTextWithShadow(textRenderer, CORNER_NAMES[corner], rightX + 4, rowY, 0xFFFFFFFF);
            context.drawCenteredTextWithShadow(textRenderer,
                String.valueOf(CrosshairIndicatorSettings.getOffset(corner, 0)),
                rightX + 102, rowY, 0xFFFFFFFF);
            context.drawCenteredTextWithShadow(textRenderer,
                String.valueOf(CrosshairIndicatorSettings.getOffset(corner, 1)),
                rightX + 170, rowY, 0xFFFFFFFF);
        }

        context.drawTextWithShadow(textRenderer, "Size and offsets: Default preset only.",
            rightX + 4, topY + 110, 0xFFB8BBC7);
    }

    /** Settings are saved once, when the screen is left. */
    @Override
    public void removed() {
        config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static final class ValueSlider extends SliderWidget {
        private final String label;
        private final int min;
        private final int max;
        private final IntConsumer onChange;

        ValueSlider(int x, int y, int width, int height, String label, int min, int max,
                int current, IntConsumer onChange) {
            super(x, y, width, height, Text.empty(), (current - min) / (double) (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            updateMessage();
        }

        private int currentInt() {
            return min + (int) Math.round(value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + currentInt()));
        }

        @Override
        protected void applyValue() {
            onChange.accept(currentInt());
        }
    }
}
