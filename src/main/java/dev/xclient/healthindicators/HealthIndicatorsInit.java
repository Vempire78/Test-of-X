package dev.xclient.healthindicators;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;

/**
 * Self-registering entrypoint for Health Indicators (same pattern as FreeLookInit).
 * Listed after dev.xclient.XClient in fabric.mod.json, so the config is already loaded.
 */
public final class HealthIndicatorsInit implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            HealthIndicatorsTracker.tick(client);
            DamageDirectionRenderer.tick(client);
        });
        HudRenderCallback.EVENT.register(
            (context, tickCounter) -> DamageDirectionRenderer.render(context, MinecraftClient.getInstance())
        );
    }
}
