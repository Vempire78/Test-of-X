package dev.xclient.keystrokes;

import java.util.Properties;

/**
 * Settings for the Keystrokes HUD. Stored in xclient.properties under "keystrokes.".
 * Position comes from XClientConfig.keysX / keysY so the HUD editor still works.
 */
public final class KeystrokesSettings {

    /** Pressed-key colours (RGB). The first one is the default. */
    public static final int[] PRESSED_COLORS = {
        0xFFFFFF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFFFF55, 0xB44CFF
    };
    public static final String[] PRESSED_NAMES = {
        "White", "Green", "Aqua", "Red", "Yellow", "Purple"
    };

    public static final int[] SIZES = {14, 16, 18, 20, 22, 24, 26, 28, 30};
    public static final int[] BG_ALPHAS = {0, 64, 96, 128, 160, 200, 255};

    public static int keySize = 20;
    public static int gap = 2;
    public static int bgAlpha = 128;
    public static int pressedRgb = 0xFFFFFF;
    public static boolean showMouse = true;
    public static boolean showSpace = true;

    public static int bgColor() {
        return bgAlpha << 24;
    }

    public static int pressedColor() {
        return 0xFF000000 | pressedRgb;
    }

    public static void load(Properties values) {
        keySize = clamp(intValue(values, "keystrokes.size", 20), 8, 40);
        gap = clamp(intValue(values, "keystrokes.gap", 2), 0, 8);
        bgAlpha = clamp(intValue(values, "keystrokes.bg_alpha", 128), 0, 255);
        pressedRgb = intValue(values, "keystrokes.pressed_rgb", 0xFFFFFF) & 0xFFFFFF;
        showMouse = Boolean.parseBoolean(values.getProperty("keystrokes.show_mouse", "true"));
        showSpace = Boolean.parseBoolean(values.getProperty("keystrokes.show_space", "true"));
    }

    public static void save(Properties values) {
        values.setProperty("keystrokes.size", Integer.toString(keySize));
        values.setProperty("keystrokes.gap", Integer.toString(gap));
        values.setProperty("keystrokes.bg_alpha", Integer.toString(bgAlpha));
        values.setProperty("keystrokes.pressed_rgb", Integer.toString(pressedRgb));
        values.setProperty("keystrokes.show_mouse", Boolean.toString(showMouse));
        values.setProperty("keystrokes.show_space", Boolean.toString(showSpace));
    }

    private static int intValue(Properties p, String key, int def) {
        try {
            return Integer.parseInt(p.getProperty(key, Integer.toString(def)));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private KeystrokesSettings() {}
}
