package dev.xclient.healthindicators.mixin;

import dev.xclient.healthindicators.HealthIndicatorsRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class HealthIndicatorsEntityRendererMixin {

    // Minecraft fills the render state from the entity: remember who owns it.
    @Inject(
        method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
        at = @At("RETURN")
    )
    private void xclient$healthIndicatorsOwner(LivingEntity entity, LivingEntityRenderState state,
            float tickDelta, CallbackInfo ci) {
        HealthIndicatorsRenderer.rememberOwner(state, entity);
    }

    // After the entity is drawn, draw the indicators above it.
    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
        at = @At("RETURN")
    )
    private void xclient$healthIndicatorsRender(LivingEntityRenderState state, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        HealthIndicatorsRenderer.render(state, matrices, vertexConsumers);
    }
}
