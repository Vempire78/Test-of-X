package dev.xclient.armorhud;

import java.util.Properties;

/**
 * Settings for the Armor HUD (ported from armor-hud 26.3 by berdinskiybear).
 * Stored in xclient.properties under the "armorhud." prefix.
 */
public final class ArmorHudSettings {

    public enum DurabilityDisplay { NUMERIC, PERCENTAGE, BAR, NONE }

    public enum Orientation { HORIZONTAL, VERTICAL }

    /** Which slots are drawn: NOT_EMPTY hides empty slots, ALWAYS shows all four. */
    public enum Visibility { ALWAYS, NOT_EMPTY, DAMAGED_ONLY }

    /** Set by ModuleManager, kept in sync with the module toggle. */
    public static boolean enabled = false;

    public static boolean showArmor = true;
    public static boolean showMainHand = false;
    public static boolean showOffHand = true;
    public static boolean showIcons = true;
    public static boolean showWarning = true;
    public static boolean reversed = false;
    public static boolean playBreakSound = false;

    public static DurabilityDisplay durabilityDisplay = DurabilityDisplay.NUMERIC;
    public static Orientation orientation = Orientation.HORIZONTAL;
    public static Visibility visibility = Visibility.NOT_EMPTY;

    /** Warn when an item has at most this many uses left. */
    public static int warnValue = 20;
    /** Warn when an item has at most this percentage left (0-100). */
    public static int warnPercent = 10;

    /** Top-left position of the widget in screen pixels. */
    public static int x = 8;
    public static int y = 100;

    /** Icon size and spacing in pixels. */
    public static int slotSize = 18;

    public static void load(Properties values) {
        showArmor = bool(values, "armorhud.show_armor", true);
        showMainHand = bool(values, "armorhud.show_mainhand", false);
        showOffHand = bool(values, "armorhud.show_offhand", true);
        showIcons = bool(values, "armorhud.show_icons", true);
        showWarning = bool(values, "armorhud.show_warning", true);
        reversed = bool(values, "armorhud.reversed", false);
        playBreakSound = bool(values, "armorhud.play_break_sound", false);
        durabilityDisplay = enumValue(values, "armorhud.durability_display", DurabilityDisplay.class, DurabilityDisplay.NUMERIC);
        orientation = enumValue(values, "armorhud.orientation", Orientation.class, Orientation.HORIZONTAL);
        visibility = enumValue(values, "armorhud.visibility", Visibility.class, Visibility.NOT_EMPTY);
        warnValue = clamp(intValue(values, "armorhud.warn_value", 20), 0, 1000);
        warnPercent = clamp(intValue(values, "armorhud.warn_percent", 10), 0, 100);
        x = intValue(values, "armorhud.x", 8);
        y = intValue(values, "armorhud.y", 100);
        slotSize = clamp(intValue(values, "armorhud.slot_size", 18), 10, 40);
    }

    public static void save(Properties values) {
        values.setProperty("armorhud.show_armor", Boolean.toString(showArmor));
        values.setProperty("armorhud.show_mainhand", Boolean.toString(showMainHand));
        values.setProperty("armorhud.show_offhand", Boolean.toString(showOffHand));
        values.setProperty("armorhud.show_icons", Boolean.toString(showIcons));
        values.setProperty("armorhud.show_warning", Boolean.toString(showWarning));
        values.setProperty("armorhud.reversed", Boolean.toString(reversed));
        values.setProperty("armorhud.play_break_sound", Boolean.toString(playBreakSound));
        values.setProperty("armorhud.durability_display", durabilityDisplay.name());
        values.setProperty("armorhud.orientation", orientation.name());
        values.setProperty("armorhud.visibility", visibility.name());
        values.setProperty("armorhud.warn_value", Integer.toString(warnValue));
        values.setProperty("armorhud.warn_percent", Integer.toString(warnPercent));
        values.setProperty("armorhud.x", Integer.toString(x));
        values.setProperty("armorhud.y", Integer.toString(y));
        values.setProperty("armorhud.slot_size", Integer.toString(slotSize));
    }

    private static boolean bool(Properties p, String key, boolean def) {
        return Boolean.parseBoolean(p.getProperty(key, Boolean.toString(def)));
    }

    private static int intValue(Properties p, String key, int def) {
        try {
            return Integer.parseInt(p.getProperty(key, Integer.toString(def)));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static <E extends Enum<E>> E enumValue(Properties p, String key, Class<E> type, E def) {
        try {
            return Enum.valueOf(type, p.getProperty(key, def.name()));
        } catch (IllegalArgumentException e) {
            return def;
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private ArmorHudSettings() {}
          }
