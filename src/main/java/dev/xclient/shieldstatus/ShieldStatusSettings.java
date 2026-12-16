package dev.xclient.shieldstatus;

import java.util.Properties;

/**
 * Shield Status settings.
 * Based on Walksy's ShieldStatus (MIT License, see LICENSE-SHIELD-STATUS).
 */
public final class ShieldStatusSettings {

    public enum ShownPlayers {
        ALL,
        SELF_ONLY,
        OTHERS_ONLY;

        public ShownPlayers next() {
            ShownPlayers[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    // Stays false until the module switch is connected (Phase 1B).
    public static boolean enabled = false;
    public static ShownPlayers shownPlayers = ShownPlayers.ALL;
    public static boolean interpolate = false;
    public static int enabledColor = 0x00FF00;
    public static int disabledColor = 0xFF0000;

    private ShieldStatusSettings() {}

    public static void load(Properties values) {
        try {
            shownPlayers = ShownPlayers.valueOf(
                values.getProperty("shieldstatus.shown_players", "ALL"));
        } catch (IllegalArgumentException e) {
            shownPlayers = ShownPlayers.ALL;
        }
        interpolate = Boolean.parseBoolean(
            values.getProperty("shieldstatus.interpolate", "false"));
        enabledColor = readColor(values, "shieldstatus.enabled_color", 0x00FF00);
        disabledColor = readColor(values, "shieldstatus.disabled_color", 0xFF0000);
    }

    public static void save(Properties values) {
        values.setProperty("shieldstatus.shown_players", shownPlayers.name());
        values.setProperty("shieldstatus.interpolate", Boolean.toString(interpolate));
        values.setProperty("shieldstatus.enabled_color", Integer.toString(enabledColor));
        values.setProperty("shieldstatus.disabled_color", Integer.toString(disabledColor));
    }

    private static int readColor(Properties values, String key, int fallback) {
        try {
            return Integer.parseInt(values.getProperty(key, Integer.toString(fallback))) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
