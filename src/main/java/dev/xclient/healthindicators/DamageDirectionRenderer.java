package dev.xclient.healthindicators;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Damage direction indicators: an arc on screen pointing at whoever hurt you.
 * Ported from Health Indicators (works in singleplayer worlds, like the original).
 */
public final class DamageDirectionRenderer {

    private static int timeSinceLastDamage = Integer.MAX_VALUE;
    private static LivingEntity attacker;

    private DamageDirectionRenderer() {}

    public static void markDamageToPlayer(LivingEntity livingEntity) {
        timeSinceLastDamage = 0;
        attacker = livingEntity;
    }

    public static void tick(MinecraftClient client) {
        if (timeSinceLastDamage != Integer.MAX_VALUE) {
            timeSinceLastDamage++;
        }
        if (attacker == null || attacker.isDead() || attacker.isRemoved()) {
            timeSinceLastDamage = Integer.MAX_VALUE;
            attacker = null;
        }
        if (timeSinceLastDamage == Integer.MAX_VALUE) {
            attacker = null;
        }
    }

    public static void render(DrawContext context, MinecraftClient client) {
        if (!HealthIndicatorsSettings.enabled || !HealthIndicatorsSettings.ddiEnabled
                || !client.isInSingleplayer() || client.options.hudHidden) {
            return;
        }
        PlayerEntity player = client.player;
        if (player == null || attacker == null) {
            return;
        }
        if (timeSinceLastDamage > HealthIndicatorsSettings.ddiTime * 20) {
            return;
        }

        Vec3d playerPos = player.getPos();
        Vec3d attackerPos = attacker.getPos();
        double deltaX = attackerPos.x - playerPos.x;
        double deltaZ = attackerPos.z - playerPos.z;

        float yawToAttacker = (float) Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0f;
        yawToAttacker = MathHelper.wrapDegrees(yawToAttacker);
        float deltaYaw = MathHelper.wrapDegrees(yawToAttacker - player.getYaw());

        int centerX = context.getScaledWindowWidth() / 2;
        int centerY = context.getScaledWindowHeight() / 2;
        float angle = (float) Math.toRadians(deltaYaw);

        int alpha = 255;
        if (HealthIndicatorsSettings.ddiFade) {
            int fadeDelay = (HealthIndicatorsSettings.ddiTime - HealthIndicatorsSettings.ddiFadeTime) * 20;
            if (timeSinceLastDamage >= fadeDelay) {
                float progress = Math.min(
                    (timeSinceLastDamage - fadeDelay) / (float) (Math.max(1, HealthIndicatorsSettings.ddiFadeTime) * 20),
                    1.0f);
                alpha = 255 - (int) (255 * progress);
            }
        }
        drawArcIndicator(context, centerX, centerY, angle, HealthIndicatorsSettings.ddiScale,
            HealthIndicatorsSettings.ddiColor, alpha);
    }

    private static void drawArcIndicator(DrawContext context, int centerX, int centerY, float directionAngle,
            float scale, int rgb, int alpha) {
        float radius = 28.0f * scale;
        float arcSpan = 50.0f;
        float thickness = 1.6f * scale;
        int segments = 20;

        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        int mainColor = (alpha << 24) | (r << 16) | (g << 8) | b;
        int darkerAlpha = (int) (alpha * 0.25f);
        int darkerColor = (darkerAlpha << 24) | ((r * 2 / 3) << 16) | ((g * 2 / 3) << 8) | (b * 2 / 3);

        for (int i = 0; i < segments; i++) {
            float t1 = (float) i / segments;
            float t2 = (float) (i + 1) / segments;
            float angle1 = directionAngle - (float) Math.toRadians(arcSpan / 2.0f) + (float) Math.toRadians(arcSpan * t1);
            float angle2 = directionAngle - (float) Math.toRadians(arcSpan / 2.0f) + (float) Math.toRadians(arcSpan * t2);

            float x1Inner = centerX + radius * MathHelper.sin(angle1);
            float y1Inner = centerY - radius * MathHelper.cos(angle1);
            float x2Inner = centerX + radius * MathHelper.sin(angle2);
            float y2Inner = centerY - radius * MathHelper.cos(angle2);
            float x1Outer = centerX + (radius + thickness) * MathHelper.sin(angle1);
            float y1Outer = centerY - (radius + thickness) * MathHelper.cos(angle1);
            float x2Outer = centerX + (radius + thickness) * MathHelper.sin(angle2);
            float y2Outer = centerY - (radius + thickness) * MathHelper.cos(angle2);

            drawQuad(context, x1Inner, y1Inner, x2Inner, y2Inner, x2Outer, y2Outer, x1Outer, y1Outer, mainColor);
        }

        for (int i = 0; i < segments; i++) {
            float t1 = (float) i / segments;
            float t2 = (float) (i + 1) / segments;
            float angle1 = directionAngle - (float) Math.toRadians(arcSpan / 2.0f) + (float) Math.toRadians(arcSpan * t1);
            float angle2 = directionAngle - (float) Math.toRadians(arcSpan / 2.0f) + (float) Math.toRadians(arcSpan * t2);

            float x1 = centerX + (radius + thickness) * MathHelper.sin(angle1);
            float y1 = centerY - (radius + thickness) * MathHelper.cos(angle1);
            float x2 = centerX + (radius + thickness) * MathHelper.sin(angle2);
            float y2 = centerY - (radius + thickness) * MathHelper.cos(angle2);
            float x1Outer = centerX + (radius + thickness + 1.0f * scale) * MathHelper.sin(angle1);
            float y1Outer = centerY - (radius + thickness + 1.0f * scale) * MathHelper.cos(angle1);
            float x2Outer = centerX + (radius + thickness + 1.0f * scale) * MathHelper.sin(angle2);
            float y2Outer = centerY - (radius + thickness + 1.0f * scale) * MathHelper.cos(angle2);

            drawQuad(context, x1, y1, x2, y2, x2Outer, y2Outer, x1Outer, y1Outer, darkerColor);
        }

        drawArrowPointer(context, centerX, centerY, directionAngle, radius, scale, mainColor);
    }

    private static void drawArrowPointer(DrawContext context, int centerX, int centerY, float directionAngle,
            float radius, float scale, int color) {
        float arrowLength = 6.0f * scale;
        float arrowWidth = 4.5f * scale;

        float arrowBaseX = centerX + radius * MathHelper.sin(directionAngle);
        float arrowBaseY = centerY - radius * MathHelper.cos(directionAngle);
        float arrowTipX = centerX + (radius + arrowLength) * MathHelper.sin(directionAngle);
        float arrowTipY = centerY - (radius + arrowLength) * MathHelper.cos(directionAngle);

        float perpAngle = directionAngle + (float) Math.PI / 2.0f;
        float leftWingX = arrowBaseX + arrowWidth * MathHelper.sin(perpAngle);
        float leftWingY = arrowBaseY - arrowWidth * MathHelper.cos(perpAngle);
        float rightWingX = arrowBaseX - arrowWidth * MathHelper.sin(perpAngle);
        float rightWingY = arrowBaseY + arrowWidth * MathHelper.cos(perpAngle);

        float[] xs = {arrowTipX, leftWingX, rightWingX};
        float[] ys = {arrowTipY, leftWingY, rightWingY};
        sortVerticesByY(xs, ys);
        drawTriangle(context, xs, ys, color);
    }

    private static void drawQuad(DrawContext context, float x1, float y1, float x2, float y2,
            float x3, float y3, float x4, float y4, int color) {
        float[] tri1X = {x1, x2, x3};
        float[] tri1Y = {y1, y2, y3};
        float[] tri2X = {x1, x3, x4};
        float[] tri2Y = {y1, y3, y4};
        sortVerticesByY(tri1X, tri1Y);
        drawTriangle(context, tri1X, tri1Y, color);
        sortVerticesByY(tri2X, tri2Y);
        drawTriangle(context, tri2X, tri2Y, color);
    }

    private static void sortVerticesByY(float[] xs, float[] ys) {
        if (ys[0] > ys[1]) swap(xs, ys, 0, 1);
        if (ys[0] > ys[2]) swap(xs, ys, 0, 2);
        if (ys[1] > ys[2]) swap(xs, ys, 1, 2);
    }

    private static void swap(float[] xs, float[] ys, int i, int j) {
        float tx = xs[i];
        xs[i] = xs[j];
        xs[j] = tx;
        float ty = ys[i];
        ys[i] = ys[j];
        ys[j] = ty;
    }

    private static void drawTriangle(DrawContext context, float[] xs, float[] ys, int color) {
        float minY = ys[0];
        float midY = ys[1];
        float maxY = ys[2];
        if (minY == maxY) return;

        for (int y = (int) Math.floor(minY); y <= (int) Math.ceil(maxY); y++) {
            if (y < minY || y > maxY) continue;
            boolean inSecondHalf = y > midY;
            float xa;
            float xb;
            if (!inSecondHalf) {
                xa = interpolate(xs[0], ys[0], xs[1], ys[1], y);
                xb = interpolate(xs[0], ys[0], xs[2], ys[2], y);
            } else {
                xa = interpolate(xs[1], ys[1], xs[2], ys[2], y);
                xb = interpolate(xs[0], ys[0], xs[2], ys[2], y);
            }
            if (xa > xb) {
                float tmp = xa;
                xa = xb;
                xb = tmp;
            }
            context.fill((int) xa, y, (int) xb + 1, y + 1, color);
        }
    }

    private static float interpolate(float x1, float y1, float x2, float y2, float y) {
        if (y1 == y2) return x1;
        return x1 + (x2 - x1) * (y - y1) / (y2 - y1);
    }
}
