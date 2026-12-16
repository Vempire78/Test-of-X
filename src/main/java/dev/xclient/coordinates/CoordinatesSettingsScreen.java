package dev.xclient.coordinates;

import dev.xclient.XClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class CoordinatesSettingsScreen extends Screen {

    private final XClientConfig config;
    private final Screen parent;

    public CoordinatesSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Coordinates"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 115;
        int y = Math.max(34, height / 2 - 40);

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Preset: " + CoordinatesSettings.preset.label),
            button -> {
                CoordinatesSettings.preset = CoordinatesSettings.preset.next();
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(x, y + 32, 230, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int y = Math.max(34, height / 2 - 40);
        context.drawCenteredTextWithShadow(textRenderer, "COORDINATES", width / 2, y - 22, 0xFF8CC8FF);
        super.render(context, mouseX, mouseY, delta);

        // Live sample of the selected preset.
        CoordinatesRenderer.renderPreview(context, textRenderer, width / 2 - 40, y + 64, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
