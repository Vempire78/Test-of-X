package dev.xclient.shieldstatus.mixin;

import dev.xclient.shieldstatus.ShieldStatusSettings;
import dev.xclient.shieldstatus.ShieldStatusTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ShieldStatusClientNetworkMixin {

    @Inject(
        method = "onPlaySound(Lnet/minecraft/network/packet/s2c/play/PlaySoundS2CPacket;)V",
        at = @At("HEAD")
    )
    private void xclient$shieldStatusSound(PlaySoundS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        // Packets are handled twice (network thread, then game thread): only use the game thread.
        if (!ShieldStatusSettings.enabled || !client.isOnThread()) {
            return;
        }
        String id = packet.getSound().getKey().map(key -> key.getValue().toString()).orElse("");
        if (id.contains("shield.break")) {
            ShieldStatusTracker.onShieldBreakSound(packet.getX(), packet.getY(), packet.getZ());
        }
    }
}
