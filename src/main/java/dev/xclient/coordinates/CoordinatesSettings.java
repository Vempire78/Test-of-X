package dev.xclient.coordinates;

import java.util.Properties;

/**
 * Coordinates HUD settings. Stored in xclient.properties under "coords.preset".
 * Position still comes from XClientConfig.coordsX / coordsY so the HUD editor keeps working.
 *
 * DEFAULT is the original one-line display: "XYZ: 12.3 64.0 -5.1".
 * LUNAR is the three-line display: X / Y / Z with a facing sign and a compass direction.
 */
public final class CoordinatesSettings {

    public enum Preset {
        DEFAULT("Default"),
        LUNAR("Lunar preset");

        public final String label;

        Preset(String label) {
            this.label = label;
        }

        public Preset next() {
            Preset[] all = values();
            return all[(ordinal() + 1) % all.length];
        }
    }

    public static Preset preset = Preset.DEFAULT;

    private CoordinatesSettings() {}

    public static void load(Properties values) {
        try {
            preset = Preset.valueOf(values.getProperty("coords.preset", "DEFAULT"));
        } catch (IllegalArgumentException e) {
            preset = Preset.DEFAULT;
        }
    }

    public static void save(Properties values) {
        values.setProperty("coords.preset", preset.name());
    }
}
