package dev.xclient;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/** Small colour picker for the HitBox module: presets + Red / Green / Blue / Alpha sliders. */
public final class HitBoxColorScreen extends Screen {
    private static final int[] PRESETS = {
        0xFFFFFFFF, 0xFFFF0000, 0xFFFF8800, 0xFFFFCF40, 0xFFFFFF00, 0xFF40FF00,
        0xFF00FFFF, 0xFF0055FF, 0xFF3C78FF, 0xFFB44CFF, 0xFFFF69B4, 0xFF000000
    };

    private final String title;
    private final IntSupplier getter;
    private final IntConsumer setter;
    private final Screen parent;
    private final XClientConfig config;

    private int left;
    private int top;

    public HitBoxColorScreen(XClientConfig config, Screen parent, String title,
            IntSupplier getter, IntConsumer setter) {
        super(Text.literal("XGui - HitBox colour"));
        this.config = config;
        this.parent = parent;
        this.title = title;
        this.getter = getter;
        this.setter = setter;
    }

    @Override
    protected void init() {
        int w = Math.min(230, width - 16);
        left = width / 2 - w / 2;
        top = Math.max(30, height / 2 - 85);

        int cell = (w - 5 * 3) / 6;
        for (int i = 0; i < PRESETS.length; i++) {
            final int color = PRESETS[i];
            int cx = left + (i % 6) * (cell + 3);
            int cy = top + (i / 6) * 22;
            addDrawableChild(ButtonWidget.builder(
                Text.literal("\u25A0").styled(s -> s.withColor(color & 0xFFFFFF)),
                b -> {
                    setter.accept(color);
                    clearAndInit();
                }
            ).dimensions(cx, cy, cell, 20).build());
        }

        int y = top + 50;
        int current = getter.getAsInt();
        addDrawableChild(new Channel(left, y, w, "Red", 16, current));
        addDrawableChild(new Channel(left, y + 22, w, "Green", 8, current));
        addDrawableChild(new Channel(left, y + 44, w, "Blue", 0, current));
        addDrawableChild(new Channel(left, y + 66, w, "Alpha", 24, current));

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> client.setScreen(parent))
            .dimensions(left, y + 94, w, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top - 22, 0xFF8CC8FF);
        int w = Math.min(230, width - 16);
        int color = getter.getAsInt();
        int py = top + 50 + 92 + 26;
        context.fill(left, py, left + w, py + 14, 0xFF000000);
        context.fill(left + 1, py + 1, left + w - 1, py + 13, 0xFF555555);
        context.fill(left + 2, py + 2, left + w - 2, py + 12, color);
        context.drawCenteredTextWithShadow(textRenderer,
            String.format("#%08X", color), width / 2, py + 18, 0xFFB8BBC7);
    }

    @Override
    public void removed() {
        config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    /** One 0-255 colour channel. */
    private final class Channel extends SliderWidget {
        private final String label;
        private final int shift;

        Channel(int x, int y, int w, String label, int shift, int color) {
            super(x, y, w, 20, Text.empty(), ((color >>> shift) & 0xFF) / 255.0);
            this.label = label;
            this.shift = shift;
            updateMessage();
        }

        private int channel() {
            return (int) Math.round(value * 255.0);
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + channel()));
        }

        @Override
        protected void applyValue() {
            int color = getter.getAsInt();
            color = (color & ~(0xFF << shift)) | (channel() << shift);
            if (shift == 24 && channel() < 20) {
                color = (color & 0x00FFFFFF) | (20 << 24); // never fully invisible
            }
            setter.accept(color);
        }
    }
}
