package dev.xclient.motionblur;

import java.util.Set;
import java.util.function.Consumer;

import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.MinecraftClient;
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
 */
public final class MotionBlurRenderer {
    private static final int MODE_PRE = 0;
    private static final int MODE_SINGLE = 1;
    private static final int MODE_POST = 2;

    private static final Logger LOGGER = LoggerFactory.getLogger("XClient MotionBlur");
    private static final Identifier EFFECT_ID = Identifier.of("xclient", "motion_blur");
    private static final Set<Identifier> TARGETS = Set.of(PostEffectProcessor.MAIN);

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

    private static final float[] mvInverseArray = new float[16];
    private static final float[] projInverseArray = new float[16];
    private static final float[] prevModelViewArray = new float[16];
    private static final float[] prevProjectionArray = new float[16];
    private static final float[] deltaArray = new float[3];
    private static final float[] viewResArray = new float[2];
    private static final float[] strengthArray = new float[1];
    private static final int[] sampleArray = new int[1];
    private static final int[] profileArray = new int[1];
    private static final int[] modeArray = new int[1];

    // One shared setter (no new object every frame). It reads the arrays filled in run().
    private static final Consumer<RenderPass> UNIFORM_SETTER = pass -> {
        trySet(pass, "mvInverse", mvInverseArray);
        trySet(pass, "projInverse", projInverseArray);
        trySet(pass, "prevModelView", prevModelViewArray);
        trySet(pass, "prevProjection", prevProjectionArray);
        trySet(pass, "cameraDelta", deltaArray);
        trySet(pass, "view_res", viewResArray);
        trySet(pass, "blendFactor", strengthArray);
        trySet(pass, "sampleCount", sampleArray);
        trySet(pass, "blurProfile", profileArray);
        trySet(pass, "velocityMode", modeArray);
    };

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

    @SuppressWarnings("deprecation")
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

        mvInverse.get(mvInverseArray);
        projInverse.get(projInverseArray);
        prevModelView.get(prevModelViewArray);
        prevProjection.get(prevProjectionArray);
        deltaArray[0] = deltaX;
        deltaArray[1] = deltaY;
        deltaArray[2] = deltaZ;
        viewResArray[0] = client.getWindow().getFramebufferWidth();
        viewResArray[1] = client.getWindow().getFramebufferHeight();
        strengthArray[0] = MotionBlurSettings.strength;
        sampleArray[0] = MotionBlurSettings.quality.samples;
        profileArray[0] = MotionBlurSettings.profile.ordinal();
        modeArray[0] = mode;

        try {
            processor.render(client.getFramebuffer(), allocator, UNIFORM_SETTER);
        } catch (RuntimeException e) {
            if (!errorLogged) {
                errorLogged = true;
                LOGGER.error("Motion blur failed and will be skipped", e);
            }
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

    private static void trySet(RenderPass pass, String name, float[] values) {
        try {
            pass.setUniform(name, values);
        } catch (RuntimeException ignored) {
            // This pass does not use that value.
        }
    }

    private static void trySet(RenderPass pass, String name, int[] values) {
        try {
            pass.setUniform(name, values);
        } catch (RuntimeException ignored) {
            // This pass does not use that value.
        }
    }
                }
