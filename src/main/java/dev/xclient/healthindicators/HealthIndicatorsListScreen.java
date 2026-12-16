package dev.xclient.healthindicators;

import dev.xclient.XClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * Edit the entity list used by the blacklist / whitelist.
 * Type entity ids (minecraft:zombie) or player names, separated by commas.
 */
public final class HealthIndicatorsListScreen extends Screen {

    private final XClientConfig config;
    private final Screen parent;
    private TextFieldWidget field;

    public HealthIndicatorsListScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Health Indicators list"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        int y = Math.max(50, height / 2 - 30);

        field = new TextFieldWidget(textRenderer, x, y, 300, 20, Text.literal("Entity list"));
        field.setMaxLength(2000);
        field.setText(String.join(", ", HealthIndicatorsSettings.list));
        addDrawableChild(field);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> saveAndExit())
            .dimensions(width / 2 - 100, y + 32, 200, 20).build());
    }

    private void saveAndExit() {
        HealthIndicatorsSettings.list.clear();
        for (String entry : field.getText().split(",")) {
            String trimmed = entry.trim();
            if (!trimmed.isEmpty() && !HealthIndicatorsSettings.list.contains(trimmed)) {
                HealthIndicatorsSettings.list.add(trimmed);
            }
        }
        config.save();
        client.setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int y = Math.max(50, height / 2 - 30);
        context.drawCenteredTextWithShadow(textRenderer, "ENTITY LIST", width / 2, y - 24, 0xFF8CC8FF);
        context.drawCenteredTextWithShadow(textRenderer,
            "Entity ids like minecraft:zombie, or player names. Separate with commas.",
            width / 2, y - 10, 0xFFB8BBC7);
        context.drawCenteredTextWithShadow(textRenderer,
            "Blacklist = hide these. Whitelist = show only these.",
            width / 2, y + 62, 0xFFB8BBC7);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        saveAndExit();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
