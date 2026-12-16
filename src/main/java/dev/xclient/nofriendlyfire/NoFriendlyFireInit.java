package dev.xclient.nofriendlyfire;

import net.fabricmc.api.ClientModInitializer;

/**
 * Self-registering entrypoint for No Friendly Fire (same pattern as FreeLookInit).
 * Listed after dev.xclient.XClient in fabric.mod.json, so the config is already loaded.
 */
public final class NoFriendlyFireInit implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        NoFriendlyFireController.init();
    }
}
