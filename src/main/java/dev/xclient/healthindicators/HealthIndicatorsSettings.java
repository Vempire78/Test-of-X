package dev.xclient.healthindicators;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Health Indicators settings. Stored in xclient.properties under "healthindicators.".
 * Ported from Health Indicators by AdyTech99 (LGPL-3.0, see LICENSE-HEALTH-INDICATORS).
 *
 * The keybind is the shared XClient module keybind (None by default).
 */
public final class HealthIndicatorsSettings {

    public enum DisplayType {
        HEARTS("Hearts"), NUMBER("Number"), DYNAMIC("Dynamic");

        public final String label;

        DisplayType(String label) { this.label = label; }

        public DisplayType next() {
            DisplayType[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    /** Mirrors the module switch (set by ModuleManager, like the other modules). */
    public static boolean enabled = false;

    // What to show
    public static boolean showIndicators = true;
    public static boolean showArmor = false;

    // Who to show
    public static boolean passiveMobs = true;
    public static boolean hostileMobs = true;
    public static boolean players = true;
    public static boolean self = false;
    public static boolean showThroughWalls = false;
    /** true = the list is a blacklist, false = whitelist. */
    public static boolean blacklist = true;
    public static final List<String> list = new ArrayList<>();
    public static boolean overridePlayers = false;

    // When to show
    public static boolean afterAttack = false;
    public static int timeAfterHit = 60;
    public static boolean damagedOnly = false;
    public static int maxHealthPercentage = 100;
    public static boolean lookingAt = false;
    public static int reach = 3;
    public static boolean withinDistance = false;
    public static int distance = 64;

    // Appearance
    public static DisplayType type = DisplayType.HEARTS;
    public static int dynamicThreshold = 100;
    public static int iconsPerRow = 10;
    public static int opacity = 100;
    public static boolean heartEffects = true;
    public static int numberColor = 0xFF0000;
    public static boolean numberShadow = false;
    public static int decimals = 1;
    public static boolean percentage = false;
    public static int percentMax = 20;
    public static float size = 0.025F;
    public static double offset = 0.0;
    public static boolean higherOffsetForPlayers = false;

    // Damage direction indicators
    public static boolean ddiEnabled = false;
    public static int ddiScale = 2;
    public static int ddiColor = 0xFF0000;
    public static int ddiTime = 4;
    public static boolean ddiFade = true;
    public static int ddiFadeTime = 3;

    static {
        list.add("minecraft:armor_stand");
    }

    private HealthIndicatorsSettings() {}

    public static void load(Properties v) {
        showIndicators = bool(v, "show_indicators", true);
        showArmor = bool(v, "show_armor", false);

        passiveMobs = bool(v, "passive_mobs", true);
        hostileMobs = bool(v, "hostile_mobs", true);
        players = bool(v, "players", true);
        self = bool(v, "self", false);
        showThroughWalls = bool(v, "through_walls", false);
        blacklist = bool(v, "blacklist", true);
        overridePlayers = bool(v, "override_players", false);
        list.clear();
        String raw = v.getProperty("healthindicators.list");
        if (raw == null) {
            list.add("minecraft:armor_stand");
        } else {
            for (String entry : raw.split(",")) {
                String t = entry.trim();
                if (!t.isEmpty() && !list.contains(t)) {
                    list.add(t);
                }
            }
        }

        afterAttack = bool(v, "after_attack", false);
        timeAfterHit = num(v, "time_after_hit", 60, 0, 120);
        damagedOnly = bool(v, "damaged_only", false);
        maxHealthPercentage = num(v, "max_health_percentage", 100, 0, 100);
        lookingAt = bool(v, "looking_at", false);
        reach = num(v, "reach", 3, 0, 1024);
        withinDistance = bool(v, "within_distance", false);
        distance = num(v, "distance", 64, 0, 512);

        try {
            type = DisplayType.valueOf(v.getProperty("healthindicators.type", "HEARTS").trim());
        } catch (IllegalArgumentException e) {
            type = DisplayType.HEARTS;
        }
        dynamicThreshold = num(v, "dynamic_threshold", 100, 10, 200);
        iconsPerRow = num(v, "icons_per_row", 10, 1, 40);
        opacity = num(v, "opacity", 100, 0, 100);
        heartEffects = bool(v, "heart_effects", true);
        numberColor = num(v, "number_color", 0xFF0000, 0, 0xFFFFFF);
        numberShadow = bool(v, "number_shadow", false);
        decimals = num(v, "decimals", 1, 0, 12);
        percentage = bool(v, "percentage", false);
        percentMax = num(v, "percent_max", 20, 1, 100);
        size = (float) dbl(v, "size", 0.025, 0.0, 0.1);
        offset = dbl(v, "offset", 0.0, -50.0, 50.0);
        higherOffsetForPlayers = bool(v, "higher_offset_players", false);

        ddiEnabled = bool(v, "ddi_enabled", false);
        ddiScale = num(v, "ddi_scale", 2, 1, 8);
        ddiColor = num(v, "ddi_color", 0xFF0000, 0, 0xFFFFFF);
        ddiTime = num(v, "ddi_time", 4, 1, 8);
        ddiFade = bool(v, "ddi_fade", true);
        ddiFadeTime = num(v, "ddi_fade_time", 3, 0, 7);
    }

    public static void save(Properties v) {
        putB(v, "show_indicators", showIndicators);
        putB(v, "show_armor", showArmor);
        putB(v, "passive_mobs", passiveMobs);
        putB(v, "hostile_mobs", hostileMobs);
        putB(v, "players", players);
        putB(v, "self", self);
        putB(v, "through_walls", showThroughWalls);
        putB(v, "blacklist", blacklist);
        putB(v, "override_players", overridePlayers);
        v.setProperty("healthindicators.list", String.join(",", list));
        putB(v, "after_attack", afterAttack);
        putI(v, "time_after_hit", timeAfterHit);
        putB(v, "damaged_only", damagedOnly);
        putI(v, "max_health_percentage", maxHealthPercentage);
        putB(v, "looking_at", lookingAt);
        putI(v, "reach", reach);
        putB(v, "within_distance", withinDistance);
        putI(v, "distance", distance);
        v.setProperty("healthindicators.type", type.name());
        putI(v, "dynamic_threshold", dynamicThreshold);
        putI(v, "icons_per_row", iconsPerRow);
        putI(v, "opacity", opacity);
        putB(v, "heart_effects", heartEffects);
        putI(v, "number_color", numberColor);
        putB(v, "number_shadow", numberShadow);
        putI(v, "decimals", decimals);
        putB(v, "percentage", percentage);
        putI(v, "percent_max", percentMax);
        v.setProperty("healthindicators.size", Float.toString(size));
        v.setProperty("healthindicators.offset", Double.toString(offset));
        putB(v, "higher_offset_players", higherOffsetForPlayers);
        putB(v, "ddi_enabled", ddiEnabled);
        putI(v, "ddi_scale", ddiScale);
        putI(v, "ddi_color", ddiColor);
        putI(v, "ddi_time", ddiTime);
        putB(v, "ddi_fade", ddiFade);
        putI(v, "ddi_fade_time", ddiFadeTime);
    }

    private static boolean bool(Properties v, String key, boolean fallback) {
        return Boolean.parseBoolean(v.getProperty("healthindicators." + key, Boolean.toString(fallback)).trim());
    }

    private static int num(Properties v, String key, int fallback, int min, int max) {
        try {
            int parsed = Integer.parseInt(v.getProperty("healthindicators." + key, Integer.toString(fallback)).trim());
            return Math.max(min, Math.min(max, parsed));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double dbl(Properties v, String key, double fallback, double min, double max) {
        try {
            double parsed = Double.parseDouble(v.getProperty("healthindicators." + key, Double.toString(fallback)).trim());
            return Math.max(min, Math.min(max, parsed));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static void putB(Properties v, String key, boolean value) {
        v.setProperty("healthindicators." + key, Boolean.toString(value));
    }

    private static void putI(Properties v, String key, int value) {
        v.setProperty("healthindicators." + key, Integer.toString(value));
    }
}
