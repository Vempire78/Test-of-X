package dev.xclient.mixin;

import dev.xclient.XClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class ShieldStatusSoundMixin {
    @Inject(method = "handleStatus", at = @At("HEAD"))
    private void xclient$shieldDisabled(byte status, CallbackInfo ci) {
        if (status != 30 || !XClient.isShieldFixesEnabled()) {
            return;
        }
        Entity self = (Entity) (Object) this;
        if (!(self instanceof PlayerEntity player) || player.getWorld().isClient == false) {
            return;
        }
        player.getWorld().playSound(
            player,
            player.getX(), player.getY(), player.getZ(),
            SoundEvents.ITEM_SHIELD_BREAK,
            SoundCategory.PLAYERS,
            1.0F,
            0.8F + player.getWorld().random.nextFloat() * 0.4F
        );
    }
}
