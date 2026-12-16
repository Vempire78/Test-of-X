package dev.xclient.nofriendlyfire;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/**
 * No Friendly Fire settings. Stored in xclient.properties under "nofriendlyfire.".
 *
 * Independent XClient implementation of the "protected players" idea (written from the
 * public description of the original mod; no code from it is used).
 * Keys are None (-1) by default.
 */
public final class NoFriendlyFireSettings {

    /** Mirrors the module switch (set by ModuleManager, like the other modules). */
    public static boolean enabled = false;

    /** Protected players, names as typed (compared ignoring upper/lower case). */
    public static final List<String> friends = new ArrayList<>();

    public static int addRemoveKeyCode = -1;
    public static int clearKeyCode = -1;
    public static boolean showMessages = true;
    /** Near-tracking compass in the action bar. */
    public static boolean compass = true;

    private NoFriendlyFireSettings() {}

    public static boolean isFriend(String name) {
        if (name == null) {
            return false;
        }
        for (String friend : friends) {
            if (friend.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    public static boolean add(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty() || isFriend(trimmed)) {
            return false;
        }
        friends.add(trimmed);
        return true;
    }

    public static boolean remove(String name) {
        if (name == null) {
            return false;
        }
        return friends.removeIf(friend -> friend.equalsIgnoreCase(name.trim()));
    }

    public static void load(Properties values) {
        addRemoveKeyCode = readInt(values, "nofriendlyfire.add_remove_key", -1);
        clearKeyCode = readInt(values, "nofriendlyfire.clear_key", -1);
        showMessages = Boolean.parseBoolean(values.getProperty("nofriendlyfire.show_messages", "true"));
        compass = Boolean.parseBoolean(values.getProperty("nofriendlyfire.compass", "true"));

        friends.clear();
        String raw = values.getProperty("nofriendlyfire.friends", "");
        for (String entry : raw.split(",")) {
            add(entry);
        }
    }

    public static void save(Properties values) {
        values.setProperty("nofriendlyfire.add_remove_key", Integer.toString(addRemoveKeyCode));
        values.setProperty("nofriendlyfire.clear_key", Integer.toString(clearKeyCode));
        values.setProperty("nofriendlyfire.show_messages", Boolean.toString(showMessages));
        values.setProperty("nofriendlyfire.compass", Boolean.toString(compass));
        values.setProperty("nofriendlyfire.friends", String.join(",", friends));
    }

    private static int readInt(Properties values, String key, int fallback) {
        try {
            return Math.max(-1, Integer.parseInt(values.getProperty(key, Integer.toString(fallback)).trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** For display only. */
    public static String summary() {
        return friends.size() + (friends.size() == 1 ? " player" : " players");
    }

    public static String lower(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
