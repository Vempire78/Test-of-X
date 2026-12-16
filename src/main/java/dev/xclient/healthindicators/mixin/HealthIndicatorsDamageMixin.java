package dev.xclient.healthindicators.mixin;

import dev.xclient.healthindicators.DamageDirectionRenderer;
import dev.xclient.healthindicators.HealthIndicatorsTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class HealthIndicatorsDamageMixin {

    @Inject(
        method = "onDamaged(Lnet/minecraft/entity/damage/DamageSource;)V",
        at = @At("TAIL")
    )
    private void xclient$healthIndicatorsDamaged(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.getWorld().isClient()) {
            return;
        }
        HealthIndicatorsTracker.onDamage(source, self);
        if (source.getAttacker() instanceof LivingEntity attacker
                && self == MinecraftClient.getInstance().player) {
            DamageDirectionRenderer.markDamageToPlayer(attacker);
        }
    }
  }
  
