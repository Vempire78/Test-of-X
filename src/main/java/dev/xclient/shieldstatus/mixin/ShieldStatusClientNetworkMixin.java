package dev.xclient.shieldstatus.mixin;

import dev.xclient.shieldstatus.ShieldStatusSettings;
import dev.xclient.shieldstatus.ShieldStatusTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Three ways the server can tell us that another player's shield was disabled.
 * Each one only sets the same timer, so it does not matter if more than one arrives.
 */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class ShieldStatusClientNetworkMixin {

    /** A shield-break sound played at a position. */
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

    /** A shield-break sound that is attached to one entity (we know exactly who). */
    @Inject(
        method = "onPlaySoundFromEntity(Lnet/minecraft/network/packet/s2c/play/PlaySoundFromEntityS2CPacket;)V",
        at = @At("HEAD"),
        require = 0
    )
    private void xclient$shieldStatusEntitySound(PlaySoundFromEntityS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!ShieldStatusSettings.enabled || !client.isOnThread() || client.world == null) {
            return;
        }
        String id = packet.getSound().getKey().map(key -> key.getValue().toString()).orElse("");
        if (!id.contains("shield.break")) {
            return;
        }
        Entity entity = client.world.getEntityById(packet.getEntityId());
        if (entity instanceof PlayerEntity player) {
            ShieldStatusTracker.onShieldBreakSoundFromEntity(player);
        }
    }

    /** The classic message: entity status 30 = "this player's shield was disabled". */
    @Inject(
        method = "onEntityStatus(Lnet/minecraft/network/packet/s2c/play/EntityStatusS2CPacket;)V",
        at = @At("HEAD"),
        require = 0
    )
    private void xclient$shieldStatusEntityStatus(EntityStatusS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!ShieldStatusSettings.enabled || !client.isOnThread() || client.world == null) {
            return;
        }
        if (packet.getStatus() == 30 && packet.getEntity(client.world) instanceof PlayerEntity player) {
            ShieldStatusTracker.onShieldDisabled(player);
        }
    }
}
