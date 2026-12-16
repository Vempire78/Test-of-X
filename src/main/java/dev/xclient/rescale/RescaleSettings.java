package dev.xclient.rescale;

import java.util.Properties;

/**
 * Rescale (stretched resolution) settings.
 * Idea: Rescale by TCD1234 (https://modrinth.com/mod/rescale). This is an independent
 * implementation written for XClient.
 */
public final class RescaleSettings {
    public static final float MIN_RATIO = 0.5F;
    public static final float MAX_RATIO = 3.0F;

    public enum Preset {
        R_4_3("4:3", 4.0F / 3.0F),
        R_5_4("5:4", 1.25F),
        R_16_10("16:10", 1.6F),
        R_16_9("16:9", 16.0F / 9.0F),
        CUSTOM("Custom", 0.0F);

        public final String label;
        public final float ratio;

        Preset(String label, float ratio) {
            this.label = label;
            this.ratio = ratio;
        }

        public Preset next() {
            Preset[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    // Stays false until the module switch is connected (Phase 1B).
    public static boolean enabled = false;
    public static Preset preset = Preset.R_4_3;
    public static float customRatio = 1.5F;

    private RescaleSettings() {}

    public static float clampRatio(float value) {
        return Math.max(MIN_RATIO, Math.min(MAX_RATIO, value));
    }

    /** The ratio that is used right now (width divided by height). */
    public static float effectiveRatio() {
        return preset == Preset.CUSTOM ? clampRatio(customRatio) : preset.ratio;
    }

    public static void load(Properties values) {
        try {
            preset = Preset.valueOf(values.getProperty("rescale.preset", "R_4_3"));
        } catch (IllegalArgumentException e) {
            preset = Preset.R_4_3;
        }
        try {
            customRatio = Float.parseFloat(values.getProperty("rescale.custom_ratio", "1.5"));
        } catch (NumberFormatException e) {
            customRatio = 1.5F;
        }
        customRatio = clampRatio(customRatio);
    }

    public static void save(Properties values) {
        values.setProperty("rescale.preset", preset.name());
        values.setProperty("rescale.custom_ratio", Float.toString(customRatio));
    }
}