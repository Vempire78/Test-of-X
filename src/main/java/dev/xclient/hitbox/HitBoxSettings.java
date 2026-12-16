package dev.xclient.hitbox;

import java.util.Properties;

/**
 * HitBox module settings. All values are plain statics (cheap to read every frame).
 * Based on Combat Hitboxes+ by TrueWulf (Apache-2.0, see LICENSE-HITBOX-COMBAT-HITBOXES-PLUS).
 * Config keys all start with "hb." and are stored in xclient.properties.
 */
public final class HitBoxSettings {

    /** Module switch. Kept in sync by ModuleManager. */
    public static boolean enabled = false;

    // Performance
    public static double renderDistance;
    public static int maxBoxes;
    public static boolean frustumCulling;

    // What to show
    public static boolean showPlayers;
    public static boolean showMobs;
    public static boolean showProjectiles;
    public static boolean showOthers;
    public static boolean showSelfThirdPerson;
    public static boolean hideFireworks;
    public static boolean hideStuckArrows;
    public static boolean showDragonParts;
    public static boolean showVehicleSeat;

    // Extras on each box
    public static boolean highlightTarget;
    public static boolean renderEyeHeight;
    public static boolean renderLookDir;
    public static boolean lineLookDir;
    public static float lookLength;

    // Colors (ARGB)
    public static int hitBoxColor;
    public static int targetBoxColor;
    public static int eyeColor;
    public static int lookColor;
    public static int outlineColor;
    public static int shieldColor;
    public static int pearlOwnColor;
    public static int pearlEnemyColor;
    public static int pearlUnknownColor;

    // Lines
    public static float line1;
    public static double distFor2;
    public static float line2;
    public static boolean outlineEnabled;
    public static float outlineMultiplier;

    // Shield
    public static boolean shieldColorEnabled;
    public static boolean shieldOnlyTarget;

    // Pearls
    public static boolean pearlsEnabled;
    public static boolean pearlOwn;
    public static boolean pearlOthers;
    public static boolean pearlUnknown;
    public static float pearlLineWidth;

    // Weapon filter
    public static boolean weaponFilterEnabled;
    public static boolean filterOffHand;
    public static final boolean[] weaponOn = new boolean[HitBoxWeaponFilter.RULES.length];

    static {
        resetDefaults();
    }

    private HitBoxSettings() {}

    /** Resets every HitBox option (the module on/off switch is not touched). */
    public static void resetDefaults() {
        renderDistance = 48;
        maxBoxes = 40;
        frustumCulling = true;

        showPlayers = true;
        showMobs = true;
        showProjectiles = true;
        showOthers = false;
        showSelfThirdPerson = true;
        hideFireworks = true;
        hideStuckArrows = false;
        showDragonParts = true;
        showVehicleSeat = true;

        highlightTarget = true;
        renderEyeHeight = true;
        renderLookDir = true;
        lineLookDir = false;
        lookLength = 2.0F;

        hitBoxColor = 0xFFFFFFFF;
        targetBoxColor = 0xFFFF0000;
        eyeColor = 0xFFFF0000;
        lookColor = 0xFF0000FF;
        outlineColor = 0xFF000000;
        shieldColor = 0xFFFFCF40;
        pearlOwnColor = 0xFF0055FF;
        pearlEnemyColor = 0xFFFF3333;
        pearlUnknownColor = 0xFF3355CC;

        line1 = 2.5F;
        distFor2 = 32;
        line2 = 2.5F;
        outlineEnabled = false;
        outlineMultiplier = 2.0F;

        shieldColorEnabled = true;
        shieldOnlyTarget = false;

        pearlsEnabled = true;
        pearlOwn = true;
        pearlOthers = true;
        pearlUnknown = true;
        pearlLineWidth = 2.5F;

        weaponFilterEnabled = false;
        filterOffHand = true;
        for (int i = 0; i < weaponOn.length; i++) {
            weaponOn[i] = HitBoxWeaponFilter.RULES[i].defaultOn();
        }
    }

    public static void load(Properties p) {
        renderDistance = d(p, "distance", 48, 4, 128);
        maxBoxes = (int) d(p, "max_boxes", 40, 1, 200);
        frustumCulling = b(p, "frustum", true);

        showPlayers = b(p, "show.players", true);
        showMobs = b(p, "show.mobs", true);
        showProjectiles = b(p, "show.projectiles", true);
        showOthers = b(p, "show.others", false);
        showSelfThirdPerson = b(p, "show.self_third_person", true);
        hideFireworks = b(p, "hide_fireworks", true);
        hideStuckArrows = b(p, "hide_stuck_arrows", false);
        showDragonParts = b(p, "dragon_parts", true);
        showVehicleSeat = b(p, "vehicle_seat", true);

        highlightTarget = b(p, "highlight_target", true);
        renderEyeHeight = b(p, "eye_height", true);
        renderLookDir = b(p, "look_dir", true);
        lineLookDir = b(p, "look_as_line", false);
        lookLength = (float) d(p, "look_length", 2.0, 0.5, 6.0);

        hitBoxColor = c(p, "color.box", 0xFFFFFFFF);
        targetBoxColor = c(p, "color.target", 0xFFFF0000);
        eyeColor = c(p, "color.eye", 0xFFFF0000);
        lookColor = c(p, "color.look", 0xFF0000FF);
        outlineColor = c(p, "color.outline", 0xFF000000);
        shieldColor = c(p, "color.shield", 0xFFFFCF40);
        pearlOwnColor = c(p, "color.pearl_own", 0xFF0055FF);
        pearlEnemyColor = c(p, "color.pearl_enemy", 0xFFFF3333);
        pearlUnknownColor = c(p, "color.pearl_unknown", 0xFF3355CC);

        line1 = (float) d(p, "line.near", 2.5, 0.5, 8);
        distFor2 = d(p, "line.far_distance", 32, 2, 128);
        line2 = (float) d(p, "line.far", 2.5, 0.5, 8);
        outlineEnabled = b(p, "outline", false);
        outlineMultiplier = (float) d(p, "outline.multiplier", 2.0, 1.0, 4.0);

        shieldColorEnabled = b(p, "shield.enabled", true);
        shieldOnlyTarget = b(p, "shield.only_target", false);

        pearlsEnabled = b(p, "pearl.enabled", true);
        pearlOwn = b(p, "pearl.own", true);
        pearlOthers = b(p, "pearl.others", true);
        pearlUnknown = b(p, "pearl.unknown", true);
        pearlLineWidth = (float) d(p, "pearl.width", 2.5, 0.5, 8);

        weaponFilterEnabled = b(p, "filter.enabled", false);
        filterOffHand = b(p, "filter.offhand", true);
        for (int i = 0; i < weaponOn.length; i++) {
            HitBoxWeaponFilter.Rule rule = HitBoxWeaponFilter.RULES[i];
            weaponOn[i] = b(p, "filter." + rule.key(), rule.defaultOn());
        }
    }

    public static void save(Properties p) {
        s(p, "distance", renderDistance);
        s(p, "max_boxes", maxBoxes);
        s(p, "frustum", frustumCulling);

        s(p, "show.players", showPlayers);
        s(p, "show.mobs", showMobs);
        s(p, "show.projectiles", showProjectiles);
        s(p, "show.others", showOthers);
        s(p, "show.self_third_person", showSelfThirdPerson);
        s(p, "hide_fireworks", hideFireworks);
        s(p, "hide_stuck_arrows", hideStuckArrows);
        s(p, "dragon_parts", showDragonParts);
        s(p, "vehicle_seat", showVehicleSeat);

        s(p, "highlight_target", highlightTarget);
        s(p, "eye_height", renderEyeHeight);
        s(p, "look_dir", renderLookDir);
        s(p, "look_as_line", lineLookDir);
        s(p, "look_length", lookLength);

        s(p, "color.box", hitBoxColor);
        s(p, "color.target", targetBoxColor);
        s(p, "color.eye", eyeColor);
        s(p, "color.look", lookColor);
        s(p, "color.outline", outlineColor);
        s(p, "color.shield", shieldColor);
        s(p, "color.pearl_own", pearlOwnColor);
        s(p, "color.pearl_enemy", pearlEnemyColor);
        s(p, "color.pearl_unknown", pearlUnknownColor);

        s(p, "line.near", line1);
        s(p, "line.far_distance", distFor2);
        s(p, "line.far", line2);
        s(p, "outline", outlineEnabled);
        s(p, "outline.multiplier", outlineMultiplier);

        s(p, "shield.enabled", shieldColorEnabled);
        s(p, "shield.only_target", shieldOnlyTarget);

        s(p, "pearl.enabled", pearlsEnabled);
        s(p, "pearl.own", pearlOwn);
        s(p, "pearl.others", pearlOthers);
        s(p, "pearl.unknown", pearlUnknown);
        s(p, "pearl.width", pearlLineWidth);

        s(p, "filter.enabled", weaponFilterEnabled);
        s(p, "filter.offhand", filterOffHand);
        for (int i = 0; i < weaponOn.length; i++) {
            s(p, "filter." + HitBoxWeaponFilter.RULES[i].key(), weaponOn[i]);
        }
    }

    private static boolean b(Properties p, String key, boolean def) {
        return Boolean.parseBoolean(p.getProperty("hb." + key, Boolean.toString(def)));
    }

    private static double d(Properties p, String key, double def, double min, double max) {
        try {
            double v = Double.parseDouble(p.getProperty("hb." + key, Double.toString(def)));
            return Math.max(min, Math.min(max, v));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static int c(Properties p, String key, int def) {
        try {
            int v = (int) Long.parseLong(p.getProperty("hb." + key, Integer.toString(def)));
            return (v & 0xFF000000) == 0 ? v | 0xFF000000 : v;
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static void s(Properties p, String key, Object value) {
        p.setProperty("hb." + key, String.valueOf(value));
    }
}
