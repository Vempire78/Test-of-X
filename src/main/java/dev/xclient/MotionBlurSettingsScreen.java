package dev.xclient;

import dev.xclient.motionblur.MotionBlurSettings;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class MotionBlurSettingsScreen extends Screen {
    private final XClientConfig config;
    private final Screen parent;

    public MotionBlurSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Motion Blur"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 115;
        int y = Math.max(34, height / 2 - 52);

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Strength: " + MotionBlurSettings.strength),
            button -> {
                MotionBlurSettings.cycleStrength();
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Quality: " + MotionBlurSettings.quality.label
                + " (" + MotionBlurSettings.quality.samples + " samples)"),
            button -> {
                MotionBlurSettings.quality = MotionBlurSettings.quality.next();
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 24, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Blur profile: " + MotionBlurSettings.profile.label),
            button -> {
                MotionBlurSettings.profile = MotionBlurSettings.profile.next();
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 48, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Module keybind settings"),
            button -> client.setScreen(new ModuleKeybindSettingsScreen(config, this, "Motion Blur"))
        ).dimensions(x, y + 76, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(x, y + 101, 230, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int y = Math.max(34, height / 2 - 52);
        context.drawCenteredTextWithShadow(
            textRenderer, "MOTION BLUR", width / 2, y - 22, 0xFF8CC8FF
        );
        context.drawCenteredTextWithShadow(
            textRenderer, "Higher quality is smoother but lowers FPS.",
            width / 2, y + 128, 0xFFB8BBC7
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
