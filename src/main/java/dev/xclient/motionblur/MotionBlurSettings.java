package dev.xclient.motionblur;

import java.util.Properties;

/**
 * Motion Blur settings.
 * Based on Natural Motion Blur by ItsPasi
 * (https://github.com/ItsPasi/natural-motionblur-fabric), see LICENSE-MOTION-BLUR.
 */
public final class MotionBlurSettings {

    public enum Quality {
        LOW("Low", 16),
        MEDIUM("Medium", 32),
        HIGH("High", 64),
        ULTRA("Ultra", 100);

        public final String label;
        public final int samples;

        Quality(String label, int samples) {
            this.label = label;
            this.samples = samples;
        }

        public Quality next() {
            Quality[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    public enum Profile {
        UNIFORM("Uniform"),
        WEIGHTED("Weighted");

        public final String label;

        Profile(String label) {
            this.label = label;
        }

        public Profile next() {
            Profile[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    private static final float[] STRENGTHS = {0.25F, 0.5F, 0.75F, 1.0F, 1.5F, 2.0F};

    // Stays false until the module switch is connected (Phase 1B).
    public static boolean enabled = false;
    public static float strength = 1.0F;
    public static Quality quality = Quality.ULTRA;
    public static Profile profile = Profile.UNIFORM;

    private MotionBlurSettings() {}

    public static void cycleStrength() {
        int index = -1;
        for (int i = 0; i < STRENGTHS.length; i++) {
            if (Math.abs(STRENGTHS[i] - strength) < 0.001F) {
                index = i;
            }
        }
        strength = STRENGTHS[(index + 1) % STRENGTHS.length];
    }

    public static void load(Properties values) {
        try {
            strength = Float.parseFloat(values.getProperty("motionblur.strength", "1.0"));
        } catch (NumberFormatException e) {
            strength = 1.0F;
        }
        strength = Math.max(0.0F, Math.min(2.0F, strength));
        try {
            quality = Quality.valueOf(values.getProperty("motionblur.quality", "ULTRA"));
        } catch (IllegalArgumentException e) {
            quality = Quality.ULTRA;
        }
        try {
            profile = Profile.valueOf(values.getProperty("motionblur.profile", "UNIFORM"));
        } catch (IllegalArgumentException e) {
            profile = Profile.UNIFORM;
        }
    }

    public static void save(Properties values) {
        values.setProperty("motionblur.strength", Float.toString(strength));
        values.setProperty("motionblur.quality", quality.name());
        values.setProperty("motionblur.profile", profile.name());
    }
}
