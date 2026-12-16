package dev.xclient.crosshair;

import dev.xclient.CrosshairIndicatorSettingsScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Draws the crosshair indicator while you aim at a target.
 * Default preset: four corner brackets, players only.
 * JoZo Crosshair preset: a dot, four arms and four corners, players and hostile mobs.
 * Based on Better Crosshair Indicator by szokk (MIT License, see LICENSE-CROSSHAIR-INDICATOR).
 */
public final class CrosshairIndicatorRenderer {
    // Corner order: top left, top right, bottom left, bottom right.
    private static final int[] SIDE_X = {-1, 1, -1, 1};
    private static final int[] SIDE_Y = {-1, -1, 1, 1};
    // Direction the two arms of each bracket point to.
    private static final int[] ARM_X = {1, -1, 1, -1};
    private static final int[] ARM_Y = {1, 1, -1, -1};

    private CrosshairIndicatorRenderer() {}

    /** True when you aim at a player (or, if allowed, a hostile mob) within reach. */
    private static boolean isHittableTarget(MinecraftClient client, boolean includeMonsters) {
        HitResult hit = client.crosshairTarget;
        if (hit == null || hit.getType() != HitResult.Type.ENTITY) {
            return false;
        }
        Entity target = ((EntityHitResult) hit).getEntity();
        return target instanceof PlayerEntity || (includeMonsters && target instanceof Monster);
    }

    /** Used by the mixin: the vanilla plus is hidden while the JoZo reticle is shown. */
    public static boolean hidesVanillaCrosshair() {
        if (CrosshairIndicatorSettings.preset != CrosshairIndicatorSettings.Preset.JOZO) {
            return false;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen instanceof CrosshairIndicatorSettingsScreen) {
            return true;
        }
        return CrosshairIndicatorSettings.enabled
            && client.currentScreen == null
            && client.options.getPerspective().isFirstPerson()
            && isHittableTarget(client, true);
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        boolean preview = client.currentScreen instanceof CrosshairIndicatorSettingsScreen;
        boolean joZo = CrosshairIndicatorSettings.preset == CrosshairIndicatorSettings.Preset.JOZO;

        if (!preview) {
            if (!CrosshairIndicatorSettings.enabled || client.currentScreen != null) {
                return;
            }
            if (joZo && !client.options.getPerspective().isFirstPerson()) {
                return;
            }
            if (!isHittableTarget(client, joZo)) {
                return;
            }
        }

        int color = CrosshairIndicatorSettings.colorArgb();
        int centerX = (context.getScaledWindowWidth() - 1) / 2;
        int centerY = (context.getScaledWindowHeight() - 1) / 2;

        if (joZo) {
            drawJoZo(context, centerX, centerY, color);
            return;
        }

        int gap = CrosshairIndicatorSettings.size;
        int length = Math.max(1, Math.min(3, gap - 2 + 1));

        for (int corner = 0; corner < 4; corner++) {
            int cornerX = centerX + SIDE_X[corner] * gap + CrosshairIndicatorSettings.getOffset(corner, 0);
            int cornerY = centerY + SIDE_Y[corner] * gap + CrosshairIndicatorSettings.getOffset(corner, 1);
            drawBracket(context, cornerX, cornerY, ARM_X[corner], ARM_Y[corner], length, color);
        }
    }

    /**
     * JoZo reticle, measured from the picture (1 square = 1 GUI pixel, centre = 0,0):
     * centre dot; arms at 2..4 on each axis; corner Ls from 2..3 in each corner (3 pixels each).
     */
    private static void drawJoZo(DrawContext c, int cx, int cy, int color) {
        c.fill(cx, cy, cx + 1, cy + 1, color);

        c.fill(cx + 2, cy, cx + 5, cy + 1, color);
        c.fill(cx - 4, cy, cx - 1, cy + 1, color);
        c.fill(cx, cy - 4, cx + 1, cy - 1, color);
        c.fill(cx, cy + 2, cx + 1, cy + 5, color);

        // Top left
        c.fill(cx - 3, cy - 3, cx - 1, cy - 2, color);
        c.fill(cx - 3, cy - 2, cx - 2, cy - 1, color);
        // Top right
        c.fill(cx + 2, cy - 3, cx + 4, cy - 2, color);
        c.fill(cx + 3, cy - 2, cx + 4, cy - 1, color);
        // Bottom left
        c.fill(cx - 3, cy + 3, cx - 1, cy + 4, color);
        c.fill(cx - 3, cy + 2, cx - 2, cy + 3, color);
        // Bottom right
        c.fill(cx + 2, cy + 3, cx + 4, cy + 4, color);
        c.fill(cx + 3, cy + 2, cx + 4, cy + 3, color);
    }

    /** One bracket = a horizontal arm and a vertical arm that meet in the corner pixel. */
    private static void drawBracket(DrawContext context, int cornerX, int cornerY,
            int armX, int armY, int length, int color) {
        int horizontalStart = armX > 0 ? cornerX : cornerX - (length - 1);
        context.fill(horizontalStart, cornerY, horizontalStart + length, cornerY + 1, color);

        int verticalStart = armY > 0 ? cornerY : cornerY - (length - 1);
        context.fill(cornerX, verticalStart, cornerX + 1, verticalStart + length, color);
    }
}
