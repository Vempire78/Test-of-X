package dev.xclient.mixin;

import dev.xclient.XClient;
import dev.xclient.shield.ShieldFixesController;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ShieldAttackSoundMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void xclient$shieldBlockSound(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (!XClient.isShieldFixesEnabled() || !(target instanceof PlayerEntity defender)
                || player.getMainHandStack().isIn(ItemTags.AXES)) {
            return;
        }
        if (!ShieldFixesController.isUsingShield(defender, XClient.config().shieldFactorDelay)) {
            return;
        }

        Vec3d view = defender.getRotationVec(1.0F);
        Vec3d towardAttacker = player.getPos().subtract(defender.getPos()).normalize();
        Vec3d flat = new Vec3d(towardAttacker.x, 0.0, towardAttacker.z);
        if (flat.dotProduct(view) >= 0.0) {
            return;
        }

        defender.getWorld().playSound(
            defender,
            defender.getX(), defender.getY(), defender.getZ(),
            SoundEvents.ITEM_SHIELD_BLOCK,
            SoundCategory.PLAYERS,
            1.0F,
            0.8F + defender.getWorld().random.nextFloat() * 0.4F
        );
    }
}
