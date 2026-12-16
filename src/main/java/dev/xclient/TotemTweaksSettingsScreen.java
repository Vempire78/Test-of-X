package dev.xclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class TotemTweaksSettingsScreen extends Screen {
    private final XClientConfig config;
    private final Screen parent;

    public TotemTweaksSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("Totem Tweaks"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int colWidth = Math.min(190, Math.max(130, (width - 30) / 2 - 5));
        int gap = 10;
        int left = width / 2 - colWidth - gap / 2;
        int top = Math.max(12, height / 2 - 105);
        int rowHeight = 23;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Held size: " + f(config.totemSize) + "x"),
            b -> {
                config.totemSize = next(config.totemSize,
                    new float[]{0.5F,0.75F,1.0F,1.25F,1.5F,1.75F,2.0F});
                config.save(); clearAndInit();
            }).dimensions(left, top, colWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Pop size: " + f(config.popSize) + "x"),
            b -> {
                config.popSize = next(config.popSize,
                    new float[]{0.1F,0.2F,0.3F,0.4F,0.5F,0.75F,1.0F,1.25F,1.5F,2.0F});
                config.save(); clearAndInit();
            }).dimensions(left + colWidth + gap, top, colWidth, 20).build());

        addToggle(left, top + rowHeight, colWidth, "Disable equip animation",
            config.disableEquipAnimation, () -> config.disableEquipAnimation = !config.disableEquipAnimation);
        addToggle(left + colWidth + gap, top + rowHeight, colWidth, "Pop animation",
            config.popAnimation, () -> config.popAnimation = !config.popAnimation);

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Animation speed: " + config.animationSpeed),
            b -> {
                config.animationSpeed = next(config.animationSpeed, new int[]{10,20,30,40,50,60,80,100});
                config.save(); clearAndInit();
            }).dimensions(left, top + rowHeight * 2, colWidth, 20).build());

        addToggle(left + colWidth + gap, top + rowHeight * 2, colWidth, "Lock pop position",
            config.lockRotationPosition, () -> config.lockRotationPosition = !config.lockRotationPosition);

        addToggle(left, top + rowHeight * 3, colWidth, "Disable rotations",
            config.disableRotations, () -> config.disableRotations = !config.disableRotations);
        addToggle(left + colWidth + gap, top + rowHeight * 3, colWidth, "Static pop size",
            config.staticSize, () -> config.staticSize = !config.staticSize);

        addToggle(left, top + rowHeight * 4, colWidth, "Animate held size",
            config.enableTotemSizeChange, () -> config.enableTotemSizeChange = !config.enableTotemSizeChange);

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Size animation speed: " + f(config.totemSizeChangeSpeed)),
            b -> {
                config.totemSizeChangeSpeed = next(config.totemSizeChangeSpeed,
                    new float[]{0.1F,0.25F,0.5F,0.75F,1.0F,1.5F,2.0F,3.0F,4.0F,5.0F});
                config.save(); clearAndInit();
            }).dimensions(left + colWidth + gap, top + rowHeight * 4, colWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Minimum size: " + f(config.minTotemSize) + "x"),
            b -> {
                config.minTotemSize = next(config.minTotemSize,
                    new float[]{0.25F,0.5F,0.75F,1.0F,1.25F,1.5F});
                if(config.minTotemSize>config.maxTotemSize)config.maxTotemSize=config.minTotemSize;
                config.save(); clearAndInit();
            }).dimensions(left, top + rowHeight * 5, colWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Maximum size: " + f(config.maxTotemSize) + "x"),
            b -> {
                config.maxTotemSize = next(config.maxTotemSize,
                    new float[]{0.5F,0.75F,1.0F,1.25F,1.5F,1.75F,2.0F});
                if(config.maxTotemSize<config.minTotemSize)config.minTotemSize=config.maxTotemSize;
                config.save(); clearAndInit();
            }).dimensions(left + colWidth + gap, top + rowHeight * 5, colWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            b -> client.setScreen(parent)
        ).dimensions(width / 2 - 50, top + rowHeight * 6, 100, 20).build());
    }

    private void addToggle(int x, int y, int w, String label, boolean value, Runnable toggle) {
        addDrawableChild(ButtonWidget.builder(
            Text.literal(label + ": " + (value ? "ON" : "OFF")),
            b -> { toggle.run(); config.save(); clearAndInit(); }
        ).dimensions(x, y, w, 20).build());
    }

    private static float next(float value, float[] options) {
        for (int i=0;i<options.length;i++) {
            if (Math.abs(options[i]-value)<0.001F) return options[(i+1)%options.length];
        }
        return options[0];
    }

    private static int next(int value, int[] options) {
        for (int i=0;i<options.length;i++) if(options[i]==value)return options[(i+1)%options.length];
        return options[0];
    }

    private static String f(float value) { return String.format(java.util.Locale.ROOT, "%.2f", value); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "TOTEM TWEAKS",
            width / 2, Math.max(12, height / 2 - 120), 0xFF8CC8FF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
