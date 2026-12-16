package dev.xclient.freelook;

import net.minecraft.util.math.MathHelper;

/**
 * Camera angles used while free looking. Static on purpose: only the local player
 * can free look, so no per-entity fields or casts are needed.
 */
public final class FreeLookState {

    public static volatile boolean active = false;

    /** Set by the camera mixin when it really used the free look angles (safety check). */
    public static volatile boolean cameraApplied = false;
    public static float yaw;
    public static float pitch;
    private static float anchorYaw;

    private FreeLookState() {}

    public static void begin(float playerYaw, float playerPitch) {
        yaw = playerYaw;
        pitch = playerPitch;
        anchorYaw = playerYaw;
        cameraApplied = false;
        active = true;
    }

    public static void end() {
        active = false;
    }

    /** Same 0.15 factor vanilla applies to mouse movement. */
    public static void turn(double cursorDeltaX, double cursorDeltaY) {
        pitch = MathHelper.clamp(pitch + (float) (cursorDeltaY * 0.15), -90.0F, 90.0F);
        float newYaw = yaw + (float) (cursorDeltaX * 0.15);
        float limit = FreeLookSettings.maxHeadYaw;
        yaw = limit >= 360.0F
            ? newYaw
            : MathHelper.clamp(newYaw, anchorYaw - limit, anchorYaw + limit);
    }
}
