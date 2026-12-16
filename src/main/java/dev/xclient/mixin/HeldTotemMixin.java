package dev.xclient.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.xclient.XClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.render.VertexConsumerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldTotemMixin {
    @ModifyVariable(
        method = "renderFirstPersonItem",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 3
    )
    private float xclient$disableTotemEquipAnimation(
            float equipProgress,
            @Local(argsOnly = true) ItemStack item) {
        if (XClient.isTotemTweaksEnabled()
                && item.isOf(Items.TOTEM_OF_UNDYING)
                && XClient.totemConfig().disableEquipAnimation) {
            return 0.0F;
        }
        return equipProgress;
    }

    @Inject(
        method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
        at = @At("HEAD")
    )
    private void xclient$scaleHeldTotem(
            LivingEntity entity,
            ItemStack stack,
            ItemDisplayContext renderMode,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci) {
        if (!XClient.isTotemTweaksEnabled()
                || !stack.isOf(Items.TOTEM_OF_UNDYING)
                || (renderMode != ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                    && renderMode != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)) {
            return;
        }

        float size = XClient.totemConfig().heldTotemSize();
        matrices.scale(size, size, size);
    }
}
