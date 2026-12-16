package dev.xclient.mixin;

import dev.xclient.autosprintfix.AutoSprintFixState;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerAutoSprintMixin {
    @Inject(method = "onPlayerRespawn", at = @At("HEAD"))
    private void xclient$beginRespawn(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
        AutoSprintFixState.beginRespawn();
    }

    @Inject(method = "onPlayerRespawn", at = @At("TAIL"))
    private void xclient$endRespawn(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
        AutoSprintFixState.endRespawn();
    }
}
