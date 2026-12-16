package dev.xclient.freelook.mixin;

import dev.xclient.freelook.FreeLookState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * While free looking, the FIRST setRotation call made inside Camera.update (the one that copies
 * the player's rotation) gets the free look angles instead. That call happens before the camera
 * is moved back for third person, so first, back and front views all follow it.
 *
 * Only method names are used (update, setRotation). No call-site descriptor, no Shadow and no
 * copy of update's parameter list, so there is very little that can fail to match.
 */
@Mixin(Camera.class)
public abstract class FreeLookCameraMixin {

    @Unique
    private static final Logger XCLIENT_LOGGER = LoggerFactory.getLogger("XClient FreeLook");

    @Unique
    private boolean xclient$inUpdate;

    @Unique
    private int xclient$rotationCalls;

    @Unique
    private boolean xclient$loggedOnce;

    @Inject(method = "update", at = @At("HEAD"))
    private void xclient$updateStart(CallbackInfo ci) {
        this.xclient$inUpdate = true;
        this.xclient$rotationCalls = 0;
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void xclient$updateEnd(CallbackInfo ci) {
        this.xclient$inUpdate = false;
    }

    @Inject(method = "setRotation", at = @At("RETURN"))
    private void xclient$countRotation(CallbackInfo ci) {
        if (this.xclient$inUpdate) {
            this.xclient$rotationCalls++;
        }
    }

    @ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float xclient$freeLookYaw(float yaw) {
        if (xclient$shouldOverride()) {
            xclient$markApplied();
            return FreeLookState.yaw;
        }
        return yaw;
    }

    @ModifyVariable(method = "setRotation", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float xclient$freeLookPitch(float pitch) {
        if (xclient$shouldOverride()) {
            return FreeLookState.pitch;
        }
        return pitch;
    }

    @Unique
    private boolean xclient$shouldOverride() {
        if (!FreeLookState.active || !this.xclient$inUpdate || this.xclient$rotationCalls != 0) {
            return false;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null && client.getCameraEntity() == client.player;
    }

    @Unique
    private void xclient$markApplied() {
        FreeLookState.cameraApplied = true;
        if (!this.xclient$loggedOnce) {
            this.xclient$loggedOnce = true;
            XCLIENT_LOGGER.info("Free Look camera hook is working");
        }
    }
}
