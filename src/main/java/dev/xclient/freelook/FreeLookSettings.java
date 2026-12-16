package dev.xclient.freelook;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Free Look settings. Stored in xclient.properties under "freelook.".
 * Ported from Freelook by Celibistrial (AGPL-3.0, see LICENSE-FREELOOK).
 *
 * The key is None (-1) by default. It is a separate keybind, it does not toggle the module.
 */
public final class FreeLookSettings {

    /** Camera used while free looking: 1 = first person, 2 = front (second person), 3 = back (third person). */
    public static final int PERSPECTIVE_FIRST = 1;
    public static final int PERSPECTIVE_FRONT = 2;
    public static final int PERSPECTIVE_BACK = 3;

    public static final float[] YAW_LIMITS = {360.0F, 180.0F, 120.0F, 90.0F, 60.0F, 30.0F};

    /** Mirrors the module switch (set by ModuleManager, like the other modules). */
    public static boolean enabled = false;

    public static int keyCode = -1;
    public static boolean toggleMode = false;
    public static int perspective = PERSPECTIVE_BACK;
    public static float maxHeadYaw = 360.0F;
    public static final List<String> blockedServers = new ArrayList<>();

    /** Runtime only: true while connected to a server on the blocked list. */
    public static boolean blocked = false;

    private FreeLookSettings() {}

    public static void nextPerspective() {
        perspective = switch (perspective) {
            case PERSPECTIVE_FIRST -> PERSPECTIVE_FRONT;
            case PERSPECTIVE_BACK -> PERSPECTIVE_FIRST;
            default -> PERSPECTIVE_BACK;
        };
    }

    public static void nextYawLimit() {
        for (int i = 0; i < YAW_LIMITS.length; i++) {
            if (Math.abs(YAW_LIMITS[i] - maxHeadYaw) < 0.5F) {
                maxHeadYaw = YAW_LIMITS[(i + 1) % YAW_LIMITS.length];
                return;
            }
        }
        maxHeadYaw = YAW_LIMITS[0];
    }

    public static void load(Properties values) {
        keyCode = readInt(values, "freelook.key_code", -1, -1, Integer.MAX_VALUE);
        toggleMode = Boolean.parseBoolean(values.getProperty("freelook.toggle_mode", "false"));
        perspective = readInt(values, "freelook.perspective", PERSPECTIVE_BACK, 1, 3);
        maxHeadYaw = readInt(values, "freelook.max_head_yaw", 360, 5, 360);

        blockedServers.clear();
        String raw = values.getProperty("freelook.blocked_servers");
        if (raw == null) {
            blockedServers.add("hypixel.net");
        } else {
            for (String entry : raw.split(",")) {
                String trimmed = entry.trim();
                if (!trimmed.isEmpty() && !blockedServers.contains(trimmed)) {
                    blockedServers.add(trimmed);
                }
            }
        }
    }

    public static void save(Properties values) {
        values.setProperty("freelook.key_code", Integer.toString(keyCode));
        values.setProperty("freelook.toggle_mode", Boolean.toString(toggleMode));
        values.setProperty("freelook.perspective", Integer.toString(perspective));
        values.setProperty("freelook.max_head_yaw", Integer.toString(Math.round(maxHeadYaw)));
        values.setProperty("freelook.blocked_servers", String.join(",", blockedServers));
    }

    private static int readInt(Properties values, String key, int fallback, int min, int max) {
        try {
            int parsed = Integer.parseInt(values.getProperty(key, Integer.toString(fallback)).trim());
            return Math.max(min, Math.min(max, parsed));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
