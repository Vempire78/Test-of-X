package dev.xclient.motionblur;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.xclient.motionblur.mixin.PostEffectPassAccessor;
import dev.xclient.motionblur.mixin.PostEffectProcessorAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Velocity-based motion blur: every pixel is smeared along the way the
 * camera moved since the previous frame.
 * Based on Natural Motion Blur by ItsPasi
 * (https://github.com/ItsPasi/natural-motionblur-fabric), see LICENSE-MOTION-BLUR.
 *
 * First person: one blur before the entities are drawn (MODE_PRE) and one
 * after the world is finished (MODE_POST).
 * Third person or riding: one blur before the entities (MODE_SINGLE).
 *
 * Minecraft 1.21.6 version: the shader values are no longer set one by one.
 * They are written into one uniform buffer (std140 layout) that replaces the
 * placeholder buffer of the first pass of motion_blur.json.
 */
public final class MotionBlurRenderer {
    private static final int MODE_PRE = 0;
    private static final int MODE_SINGLE = 1;
    private static final int MODE_POST = 2;

    private static final Logger LOGGER = LoggerFactory.getLogger("XClient MotionBlur");
    private static final Identifier EFFECT_ID = Identifier.of("xclient", "motion_blur");
    private static final Set<Identifier> TARGETS = Set.of(PostEffectProcessor.MAIN);

    // Name of the uniform block in motion_blur.json and motion_blur.fsh.
    private static final String UNIFORM_BLOCK = "MotionBlurUniforms";
    // Size of that block in bytes (std140: 4 matrices, vec3, vec2, float, 3 ints, rounded up).
    private static final int UNIFORM_SIZE = 304;
    // 128 = uniform buffer, 2 = the CPU may write to it.
    private static final int UNIFORM_USAGE = 130;

    // Camera of the previous frame.
    private static final Matrix4f lastModelView = new Matrix4f();
    private static final Matrix4f lastProjection = new Matrix4f();
    private static double lastX, lastY, lastZ;
    private static boolean lastValid;

    // Values sent to the shader for the current frame.
    private static final Matrix4f mvInverse = new Matrix4f();
    private static final Matrix4f projInverse = new Matrix4f();
    private static final Matrix4f prevModelView = new Matrix4f();
    private static final Matrix4f prevProjection = new Matrix4f();
    private static float deltaX, deltaY, deltaZ;
    private static boolean frameActive;
    private static boolean singleMode;
    private static ObjectAllocator frameAllocator;

    // Our own uniform buffer and the shader chain it belongs to.
    private static GpuBuffer ownBuffer;
    private static PostEffectProcessor ownBufferOwner;

    private static final float STILL_LIMIT = 0.00001F;

    private static boolean errorLogged;

    private MotionBlurRenderer() {}

    private static boolean isActive() {
        if (!MotionBlurSettings.enabled || MotionBlurSettings.strength <= 0.0F) {
            return false;
        }
        return MinecraftClient.getInstance().player != null;
    }

    /** Called when the world starts to render. */
    public static void onFrameStart(ObjectAllocator allocator, Matrix4f modelView,
            Matrix4f projection, double x, double y, double z) {
        frameActive = false;
        frameAllocator = null;
        if (isActive()) {
            if (lastValid) {
                prevModelView.set(lastModelView);
                prevProjection.set(lastProjection);
                deltaX = (float) (x - lastX);
                deltaY = (float) (y - lastY);
                deltaZ = (float) (z - lastZ);
            } else {
                // First frame after switching on: no movement known yet, so no blur.
                prevModelView.set(modelView);
                prevProjection.set(projection);
                deltaX = 0.0F;
                deltaY = 0.0F;
                deltaZ = 0.0F;
            }
            modelView.invert(mvInverse);
            projection.invert(projInverse);

            // Camera did not move at all: the blur would change nothing, so skip the passes.
            boolean still = Math.abs(deltaX) < STILL_LIMIT
                && Math.abs(deltaY) < STILL_LIMIT
                && Math.abs(deltaZ) < STILL_LIMIT
                && prevModelView.equals(modelView, STILL_LIMIT)
                && prevProjection.equals(projection, STILL_LIMIT);

            MinecraftClient client = MinecraftClient.getInstance();
            singleMode = !client.options.getPerspective().isFirstPerson()
                || (client.player != null && client.player.hasVehicle());
            frameAllocator = allocator;
            frameActive = !still;
            lastValid = true;
        } else {
            lastValid = false;
        }
        lastModelView.set(modelView);
        lastProjection.set(projection);
        lastX = x;
        lastY = y;
        lastZ = z;
    }

    /** Called right before the entities are drawn. */
    public static void beforeEntities() {
        if (!frameActive) {
            return;
        }
        run(singleMode ? MODE_SINGLE : MODE_PRE);
    }

    /** Called when the world has finished rendering (before the hand and the HUD). */
    public static void afterWorld() {
        if (frameActive && !singleMode) {
            run(MODE_POST);
        }
        frameActive = false;
        frameAllocator = null;
    }

    private static void run(int mode) {
        ObjectAllocator allocator = frameAllocator;
        if (allocator == null) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PostEffectProcessor processor = loadProcessor(client);
        if (processor == null) {
            return;
        }

        try {
            List<PostEffectPass> passes = ((PostEffectProcessorAccessor) processor).xclient$getPasses();
            if (passes.isEmpty()) {
                return;
            }
            Map<String, GpuBuffer> uniformBuffers =
                ((PostEffectPassAccessor) passes.get(0)).xclient$getUniformBuffers();
            if (!uniformBuffers.containsKey(UNIFORM_BLOCK)) {
                if (!errorLogged) {
                    errorLogged = true;
                    LOGGER.error("Motion blur shader has no '{}' uniform block and will be skipped", UNIFORM_BLOCK);
                }
                return;
            }

            GpuBuffer buffer = useOwnBuffer(processor, uniformBuffers);

            // The order here must match the block in motion_blur.fsh (std140).
            try (GpuBuffer.MappedView view = RenderSystem.getDevice().createCommandEncoder().mapBuffer(buffer, false, true)) {
                Std140Builder.intoBuffer(view.data())
                    .putMat4f(mvInverse)
                    .putMat4f(projInverse)
                    .putMat4f(prevModelView)
                    .putMat4f(prevProjection)
                    .putVec3(deltaX, deltaY, deltaZ)
                    .putVec2(client.getWindow().getFramebufferWidth(), client.getWindow().getFramebufferHeight())
                    .putFloat(MotionBlurSettings.strength)
                    .putInt(MotionBlurSettings.quality.samples)
                    .putInt(MotionBlurSettings.profile.ordinal())
                    .putInt(mode);
            }

            processor.render(client.getFramebuffer(), allocator);
        } catch (RuntimeException e) {
            // The buffer may belong to a shader chain that was closed (resource reload): start fresh next frame.
            releaseOwnBuffer();
            if (!errorLogged) {
                errorLogged = true;
                LOGGER.error("Motion blur failed and will be retried", e);
            }
        }
    }

    /** Puts our buffer into the first pass (once per shader chain) and closes the placeholder it replaces. */
    private static GpuBuffer useOwnBuffer(PostEffectProcessor processor, Map<String, GpuBuffer> uniformBuffers) {
        if (processor != ownBufferOwner) {
            releaseOwnBuffer();
            ownBufferOwner = processor;
        }
        if (ownBuffer == null) {
            ownBuffer = RenderSystem.getDevice().createBuffer(
                () -> "xclient:motion_blur", UNIFORM_USAGE, UNIFORM_SIZE);
        }
        GpuBuffer current = uniformBuffers.get(UNIFORM_BLOCK);
        if (current != ownBuffer) {
            uniformBuffers.put(UNIFORM_BLOCK, ownBuffer);
            closeQuietly(current);
        }
        return ownBuffer;
    }

    private static void releaseOwnBuffer() {
        closeQuietly(ownBuffer);
        ownBuffer = null;
        ownBufferOwner = null;
    }

    private static void closeQuietly(GpuBuffer buffer) {
        if (buffer == null) {
            return;
        }
        try {
            buffer.close();
        } catch (RuntimeException ignored) {
            // Already closed.
        }
    }

    private static PostEffectProcessor loadProcessor(MinecraftClient client) {
        try {
            PostEffectProcessor processor = client.getShaderLoader().loadPostEffect(EFFECT_ID, TARGETS);
            if (processor == null && !errorLogged) {
                errorLogged = true;
                LOGGER.error("Motion blur shader could not be loaded (see the lines above this one)");
            }
            return processor;
        } catch (RuntimeException e) {
            if (!errorLogged) {
                errorLogged = true;
                LOGGER.error("Motion blur shader could not be loaded", e);
            }
            return null;
        }
    }
}
