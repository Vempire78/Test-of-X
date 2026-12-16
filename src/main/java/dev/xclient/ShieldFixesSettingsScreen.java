package dev.xclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ShieldFixesSettingsScreen extends Screen {
    private final XClientConfig config;
    private final Screen parent;

    public ShieldFixesSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Shield Fixes"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 115;
        int y = height / 2 - 35;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Factor vanilla raise delay: " + (config.shieldFactorDelay ? "ON" : "OFF")),
            button -> {
                config.shieldFactorDelay = !config.shieldFactorDelay;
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
        context.drawCenteredTextWithShadow(
            textRenderer, "SHIELD FIXES", width / 2, height / 2 - 68, 0xFF8CC8FF
        );
        context.drawCenteredTextWithShadow(
            textRenderer, "Applies the original five-tick shield-use threshold.",
            width / 2, height / 2 + 12, 0xFFB8BBC7
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
