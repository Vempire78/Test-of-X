package dev.xclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ClientHubScreen extends Screen {
    private final ModuleManager modules;
    private final XClientConfig config;
    private final Screen parent;

    public ClientHubScreen(ModuleManager modules, XClientConfig config, Screen parent) {
        super(Text.literal("XClient Settings"));
        this.modules = modules;
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 105;
        int y = height / 2 - 85;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Edit HUD positions"),
            b -> client.setScreen(new HudEditorScreen(config, this))
        ).dimensions(x, y, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Potion preset: " + config.potionPreset),
            b -> {
                String[] presets = {"Default", "JoZo", "Lunar", "Feather"};
                int index = 0;
                for (int j = 0; j < presets.length; j++) {
                    if (presets[j].equals(config.potionPreset)) {
                        index = (j + 1) % presets.length;
                        break;
                    }
                }
                config.potionPreset = presets[index];
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 25, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Cycle HUD color"),
            b -> {
                int[] colors = {0xFFFFFF, 0x8CC8FF, 0x8CFFB0, 0xFFD166, 0xFF8CA1, 0xD6A4FF};
                int next = 0;
                for (int i = 0; i < colors.length; i++) {
                    if (colors[i] == config.hudColor) {
                        next = (i + 1) % colors.length;
                        break;
                    }
                }
                config.hudColor = colors[next];
                config.save();
            }
        ).dimensions(x, y + 50, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Zoom settings"),
            b -> client.setScreen(new ZoomSettingsScreen(config, this))
        ).dimensions(x, y + 75, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Totem Tweaks settings"),
            b -> client.setScreen(new TotemTweaksSettingsScreen(config, this))
        ).dimensions(x, y + 100, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Shield Status settings"),
            b -> client.setScreen(new ShieldStatusSettingsScreen(config, this))
        ).dimensions(x, y + 125, 210, 20).build());


        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            b -> client.setScreen(parent)
        ).dimensions(x, y + 150, 210, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
            textRenderer, "XCLIENT SETTINGS", width / 2, height / 2 - 110, 0xFF8CC8FF
        );
        super.render(context, mouseX, mouseY, delta);
    }
}
