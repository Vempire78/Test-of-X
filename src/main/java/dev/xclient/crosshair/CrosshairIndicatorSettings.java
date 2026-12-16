package dev.xclient.crosshair;

import java.util.Properties;

/**
 * Crosshair Indicator settings.
 * Based on Better Crosshair Indicator by szokk (MIT License, see LICENSE-CROSSHAIR-INDICATOR).
 *
 * Corners are numbered 0 = top left, 1 = top right, 2 = bottom left, 3 = bottom right.
 * Axis is 0 = X and 1 = Y.
 */
public final class CrosshairIndicatorSettings {
    public static final int MAX_OFFSET = 10;

    public enum Preset {
        DEFAULT("Default"),
        JOZO("JoZo Crosshair");

        public final String label;

        Preset(String label) {
            this.label = label;
        }

        public Preset next() {
            Preset[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    // Stays false until the module switch is connected (Phase 1B).
    public static boolean enabled = false;
    public static Preset preset = Preset.DEFAULT;
    public static int red = 255;
    public static int green = 255;
    public static int blue = 255;
    public static int alpha = 255;
    public static int size = 4;

    private static final int[] OFFSETS = new int[8];

    private CrosshairIndicatorSettings() {}

    /** Switches to the next preset. JoZo Crosshair also sets its picture color (#C9D5D1). */
    public static void selectNextPreset() {
        preset = preset.next();
        if (preset == Preset.JOZO) {
            red = 0xC9;
            green = 0xD5;
            blue = 0xD1;
            alpha = 255;
        }
    }

    public static int getOffset(int corner, int axis) {
        return OFFSETS[corner * 2 + axis];
    }

    public static void changeOffset(int corner, int axis, int delta) {
        int index = corner * 2 + axis;
        OFFSETS[index] = Math.max(-MAX_OFFSET, Math.min(MAX_OFFSET, OFFSETS[index] + delta));
    }

    public static void resetOffsets() {
        for (int i = 0; i < OFFSETS.length; i++) {
            OFFSETS[i] = 0;
        }
    }

    public static int colorArgb() {
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    public static void load(Properties values) {
        try {
            preset = Preset.valueOf(values.getProperty("crosshair.preset", "DEFAULT"));
        } catch (IllegalArgumentException e) {
            preset = Preset.DEFAULT;
        }
        red = readInt(values, "crosshair.red", 255, 0, 255);
        green = readInt(values, "crosshair.green", 255, 0, 255);
        blue = readInt(values, "crosshair.blue", 255, 0, 255);
        alpha = readInt(values, "crosshair.alpha", 255, 0, 255);
        size = readInt(values, "crosshair.size", 4, 1, 50);
        for (int i = 0; i < OFFSETS.length; i++) {
            OFFSETS[i] = readInt(values, "crosshair.offset." + i, 0, -MAX_OFFSET, MAX_OFFSET);
        }
    }

    public static void save(Properties values) {
        values.setProperty("crosshair.preset", preset.name());
        values.setProperty("crosshair.red", Integer.toString(red));
        values.setProperty("crosshair.green", Integer.toString(green));
        values.setProperty("crosshair.blue", Integer.toString(blue));
        values.setProperty("crosshair.alpha", Integer.toString(alpha));
        values.setProperty("crosshair.size", Integer.toString(size));
        for (int i = 0; i < OFFSETS.length; i++) {
            values.setProperty("crosshair.offset." + i, Integer.toString(OFFSETS[i]));
        }
    }

    private static int readInt(Properties values, String key, int fallback, int min, int max) {
        try {
            int parsed = Integer.parseInt(values.getProperty(key, Integer.toString(fallback)));
            return Math.max(min, Math.min(max, parsed));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
