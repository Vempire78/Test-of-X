package dev.xclient.hitbox;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

/** Registers the HitBox renderer. Extra client entrypoint, so XClient.java stays untouched. */
public final class HitBoxInit implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WorldRenderEvents.AFTER_ENTITIES.register(HitBoxRenderer::render);
    }
}
