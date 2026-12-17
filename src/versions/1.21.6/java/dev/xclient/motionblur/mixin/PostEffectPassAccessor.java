package dev.xclient.motionblur.mixin;

import java.util.Map;

import com.mojang.blaze3d.buffers.GpuBuffer;
import net.minecraft.client.gl.PostEffectPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Gives the motion blur access to the uniform buffers of one shader pass (Minecraft 1.21.6). */
@Mixin(PostEffectPass.class)
public interface PostEffectPassAccessor {
    @Accessor("uniformBuffers")
    Map<String, GpuBuffer> xclient$getUniformBuffers();
}
