package dev.xclient.shieldstatus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/** Runs the Shield Status timer once per game tick. */
public final class ShieldStatusInit implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(ShieldStatusTracker::tick);
    }
}
