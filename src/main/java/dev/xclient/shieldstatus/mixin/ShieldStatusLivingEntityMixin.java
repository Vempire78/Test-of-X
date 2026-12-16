package dev.xclient.shieldstatus.mixin;

import dev.xclient.shieldstatus.ShieldStatusTracker;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class ShieldStatusLivingEntityMixin {

    @Inject(method = "handleStatus", at = @At("HEAD"))
    private void xclient$shieldStatusDisabled(byte status, CallbackInfo ci) {
        if (status == 30 && (Object) this instanceof PlayerEntity player) {
            ShieldStatusTracker.onShieldDisabled(player);
        }
    }
}