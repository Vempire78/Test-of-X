package dev.xclient.motionblur.mixin;

import java.util.List;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import dev.xclient.motionblur.MotionBlurRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft 1.21.6 version: WorldRenderer.render has a new argument list. */
@Mixin(WorldRenderer.class)
public abstract class MotionBlurWorldRendererMixin {

    @Inject(
        method = "render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
        at = @At("HEAD")
    )
    private void xclient$motionBlurStart(ObjectAllocator allocator, RenderTickCounter tickCounter,
            boolean renderBlockOutline, Camera camera, Matrix4f positionMatrix, Matrix4f projectionMatrix,
            GpuBufferSlice fog, Vector4f fogColor, boolean renderSky, CallbackInfo ci) {
        Vec3d pos = camera.getPos();
        MotionBlurRenderer.onFrameStart(allocator, positionMatrix, projectionMatrix, pos.x, pos.y, pos.z);
    }

    @Inject(
        method = "renderEntities(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/RenderTickCounter;Ljava/util/List;)V",
        at = @At("HEAD")
    )
    private void xclient$motionBlurBeforeEntities(MatrixStack matrices,
            VertexConsumerProvider.Immediate vertexConsumers, Camera camera,
            RenderTickCounter tickCounter, List<Entity> entities, CallbackInfo ci) {
        MotionBlurRenderer.beforeEntities();
    }

    @Inject(
        method = "render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
        at = @At("TAIL")
    )
    private void xclient$motionBlurEnd(ObjectAllocator allocator, RenderTickCounter tickCounter,
            boolean renderBlockOutline, Camera camera, Matrix4f positionMatrix, Matrix4f projectionMatrix,
            GpuBufferSlice fog, Vector4f fogColor, boolean renderSky, CallbackInfo ci) {
        MotionBlurRenderer.afterWorld();
    }
}
