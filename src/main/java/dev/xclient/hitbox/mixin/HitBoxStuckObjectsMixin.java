package dev.xclient.hitbox.mixin;

import dev.xclient.hitbox.HitBoxSettings;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hides arrows / bee stingers stuck in players (client side only, so the server
 * and the integrated server are never affected).
 * Based on Combat Hitboxes+ by TrueWulf (Apache-2.0).
 */
@Mixin(LivingEntity.class)
public abstract class HitBoxStuckObjectsMixin {
    @Inject(method = "getStuckArrowCount", at = @At("RETURN"), cancellable = true)
    private void xclient$hideStuckArrows(CallbackInfoReturnable<Integer> cir) {
        if (HitBoxSettings.enabled && HitBoxSettings.hideStuckArrows
                && ((LivingEntity) (Object) this).getWorld().isClient()) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "getStingerCount", at = @At("RETURN"), cancellable = true)
    private void xclient$hideStuckStingers(CallbackInfoReturnable<Integer> cir) {
        if (HitBoxSettings.enabled && HitBoxSettings.hideStuckArrows
                && ((LivingEntity) (Object) this).getWorld().isClient()) {
            cir.setReturnValue(0);
        }
    }
}
