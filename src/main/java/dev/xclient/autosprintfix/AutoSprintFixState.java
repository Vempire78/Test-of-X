package dev.xclient.autosprintfix;

import dev.xclient.XClient;

/**
 * Tracks the brief client-side respawn operation during which vanilla clears
 * sticky key states. The flag is scoped to the respawn packet handler.
 */
public final class AutoSprintFixState {
    private static volatile boolean respawnInProgress;

    private AutoSprintFixState() {
    }

    public static void beginRespawn() {
        respawnInProgress = true;
    }

    public static void endRespawn() {
        respawnInProgress = false;
    }

    public static boolean shouldPreserveStickySprint() {
        return respawnInProgress && XClient.isAutoSprintFixEnabled();
    }
}
