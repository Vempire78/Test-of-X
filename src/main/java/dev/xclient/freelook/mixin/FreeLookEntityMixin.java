package dev.xclient.freelook.mixin;

import dev.xclient.freelook.FreeLookState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While free looking, mouse movement turns the camera instead of the player. */
@Mixin(Entity.class)
public abstract class FreeLookEntityMixin {

    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void xclient$freeLookTurn(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        if (FreeLookState.active && (Object) this instanceof ClientPlayerEntity) {
            FreeLookState.turn(cursorDeltaX, cursorDeltaY);
            ci.cancel();
        }
    }
}
