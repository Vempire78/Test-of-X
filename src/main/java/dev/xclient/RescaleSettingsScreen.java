package dev.xclient;

import java.util.Locale;

import dev.xclient.rescale.RescaleSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/**
 * Settings for Rescale (stretched resolution). The world stays visible so you can
 * see the effect while you change it.
 * Idea: Rescale by TCD1234. Independent implementation for XClient.
 */
public final class RescaleSettingsScreen extends Screen {
    private static final int COLUMN_WIDTH = 200;

    private final XClientConfig config;
    private final Screen parent;
    private ButtonWidget presetButton;

    public RescaleSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Rescale"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = 8;
        int y = 34;

        presetButton = ButtonWidget.builder(
            Text.literal("Preset: " + RescaleSettings.preset.label),
            button -> {
                RescaleSettings.preset = RescaleSettings.preset.next();
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y, COLUMN_WIDTH, 18).build();
        addDrawableChild(presetButton);

        addDrawableChild(ButtonWidget.builder(
            Text.literal("-"),
            button -> stepRatio(-0.01F)
        ).dimensions(x, y + 24, 16, 18).build());

        addDrawableChild(new RatioSlider(x + 18, y + 24, COLUMN_WIDTH - 36, 18));

        addDrawableChild(ButtonWidget.builder(
            Text.literal("+"),
            button -> stepRatio(0.01F)
        ).dimensions(x + COLUMN_WIDTH - 16, y + 24, 16, 18).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Module keybind settings"),
            button -> client.setScreen(new ModuleKeybindSettingsScreen(config, this, "Rescale"))
        ).dimensions(x, y + 50, COLUMN_WIDTH, 18).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(x, y + 74, COLUMN_WIDTH, 18).build());
    }

    /** Fine adjustment: switches to Custom and starts from the ratio that is active now. */
    private void stepRatio(float delta) {
        if (RescaleSettings.preset != RescaleSettings.Preset.CUSTOM) {
            RescaleSettings.customRatio = RescaleSettings.effectiveRatio();
            RescaleSettings.preset = RescaleSettings.Preset.CUSTOM;
        }
        float next = Math.round((RescaleSettings.customRatio + delta) * 100.0F) / 100.0F;
        RescaleSettings.customRatio = RescaleSettings.clampRatio(next);
        config.save();
        clearAndInit();
    }

    /** Keep the world visible so the stretched picture can be seen. */
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(4, 28, 8 + COLUMN_WIDTH + 4, 34 + 50 + 18 + 62, 0xB0101520);

        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(
            textRenderer, "RESCALE (STRETCHED RESOLUTION)", width / 2, 8, 0xFF8CC8FF
        );

        float windowRatio = (float) MinecraftClient.getInstance().getWindow().getFramebufferWidth()
            / (float) MinecraftClient.getInstance().getWindow().getFramebufferHeight();
        int textY = 34 + 50 + 24;
        context.drawTextWithShadow(textRenderer,
            "Your screen ratio: " + String.format(Locale.ROOT, "%.2f", windowRatio),
            12, textY, 0xFFB8BBC7);
        context.drawTextWithShadow(textRenderer,
            "Active ratio: " + String.format(Locale.ROOT, "%.2f", RescaleSettings.effectiveRatio()),
            12, textY + 11, 0xFFB8BBC7);
        context.drawTextWithShadow(textRenderer,
            "Smaller than your screen = wider picture.",
            12, textY + 22, 0xFFB8BBC7);
        if (!RescaleSettings.enabled) {
            context.drawTextWithShadow(textRenderer,
                "Module is OFF: turn it on in XGui.",
                12, textY + 33, 0xFFFFC857);
        }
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

    /** Dragging this slider switches to the Custom preset. */
    private final class RatioSlider extends SliderWidget {
        RatioSlider(int x, int y, int width, int height) {
            super(x, y, width, height, Text.empty(),
                (RescaleSettings.effectiveRatio() - RescaleSettings.MIN_RATIO)
                    / (RescaleSettings.MAX_RATIO - RescaleSettings.MIN_RATIO));
            updateMessage();
        }

        private float currentRatio() {
            float raw = RescaleSettings.MIN_RATIO
                + (float) value * (RescaleSettings.MAX_RATIO - RescaleSettings.MIN_RATIO);
            return RescaleSettings.clampRatio(Math.round(raw * 100.0F) / 100.0F);
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Ratio: " + String.format(Locale.ROOT, "%.2f", currentRatio())));
        }

        @Override
        protected void applyValue() {
            RescaleSettings.customRatio = currentRatio();
            RescaleSettings.preset = RescaleSettings.Preset.CUSTOM;
            if (presetButton != null) {
                presetButton.setMessage(Text.literal("Preset: " + RescaleSettings.preset.label));
            }
        }
    }
}
