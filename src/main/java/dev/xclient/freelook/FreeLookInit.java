package dev.xclient.freelook;

import net.fabricmc.api.ClientModInitializer;

/**
 * Self-registering entrypoint for Free Look (same pattern as ShieldStatusInit and HitBoxInit).
 * Listed after dev.xclient.XClient in fabric.mod.json, so the config is already loaded.
 */
public final class FreeLookInit implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FreeLookController.init();
    }
}
