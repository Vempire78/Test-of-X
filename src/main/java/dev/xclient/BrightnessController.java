package dev.xclient;

import dev.xclient.mixin.SimpleOptionAccessorMixin;
import net.minecraft.client.option.GameOptions;

/**
 * Applies client-side full-scene brightness by temporarily raising Minecraft's gamma.
 * The raw option value is used because vanilla's gamma slider intentionally clamps to 0..1.
 */
public final class BrightnessController {
    private static GameOptions activeOptions;
    private static double originalGamma;
    private static double appliedGamma;
    private static boolean active;
    private static boolean restoreAfterWrite;

    private BrightnessController() {
    }

    public static void update(GameOptions options, boolean shouldBeActive, int brightnessLevel) {
        if (options == null) {
            return;
        }

        if (!shouldBeActive) {
            if (active && activeOptions == options) {
                setRawGamma(options, originalGamma);
            }
            active = false;
            activeOptions = null;
            restoreAfterWrite = false;
            return;
        }

        if (!active || activeOptions != options) {
            if (active && activeOptions != null) {
                setRawGamma(activeOptions, originalGamma);
            }

            activeOptions = options;
            originalGamma = options.getGamma().getValue();
            active = true;
        }

        double amount = Math.max(0.0, Math.min(100.0, brightnessLevel)) / 100.0;
        appliedGamma = originalGamma + ((15.0 - originalGamma) * amount);
        setRawGamma(options, appliedGamma);
    }

    public static void beforeOptionsWrite(GameOptions options) {
        if (active && activeOptions == options) {
            setRawGamma(options, originalGamma);
            restoreAfterWrite = true;
        }
    }

    public static void afterOptionsWrite(GameOptions options) {
        if (restoreAfterWrite && active && activeOptions == options) {
            setRawGamma(options, appliedGamma);
        }
        restoreAfterWrite = false;
    }

    private static void setRawGamma(GameOptions options, double value) {
        ((SimpleOptionAccessorMixin) (Object) options.getGamma()).xclient$setValue(value);
    }
}
