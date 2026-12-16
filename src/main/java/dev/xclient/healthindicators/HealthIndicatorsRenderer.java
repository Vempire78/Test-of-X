package dev.xclient.healthindicators;

import java.util.Locale;
import java.util.WeakHashMap;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

/**
 * Draws hearts / numbers / armor points above entities.
 * Ported from the rendering code of Health Indicators (EntityRendererMixin + RenderUtils).
 * Uses Minecraft's own heart and armor sprites (so resource packs change them).
 */
public final class HealthIndicatorsRenderer {

    private static final int FULL_LIGHT = 15728880;
    private static final WeakHashMap<LivingEntityRenderState, LivingEntity> OWNERS = new WeakHashMap<>();

    private HealthIndicatorsRenderer() {}

    public static void rememberOwner(LivingEntityRenderState state, LivingEntity entity) {
        OWNERS.put(state, entity);
    }

    public static void render(LivingEntityRenderState state, MatrixStack matrices, VertexConsumerProvider consumers) {
        if (!HealthIndicatorsSettings.enabled) {
            return;
        }
        LivingEntity entity = OWNERS.get(state);
        if (entity == null || !HealthIndicatorsTracker.isTracked(entity)) {
            return;
        }

        if (HealthIndicatorsSettings.showIndicators) {
            switch (HealthIndicatorsSettings.type) {
                case HEARTS -> renderHearts(entity, state, matrices, consumers);
                case NUMBER -> renderNumber(entity, state, matrices, consumers);
                case DYNAMIC -> {
                    if (entity.getMaxHealth() > HealthIndicatorsSettings.dynamicThreshold) {
                        renderNumber(entity, state, matrices, consumers);
                    } else {
                        renderHearts(entity, state, matrices, consumers);
                    }
                }
            }
        }
        if (HealthIndicatorsSettings.showArmor) {
            renderArmorPoints(entity, state, matrices, consumers);
        }
    }

    // ------------------------------------------------------------------ helpers

    /** True when the name tag is shown (or the player option forces the higher offset). */
    private static boolean needsHigherOffset(LivingEntity entity, LivingEntityRenderState state) {
        MinecraftClient client = MinecraftClient.getInstance();
        double d = state.squaredDistanceToCamera;
        return (state.displayName != null
                || (HealthIndicatorsSettings.higherOffsetForPlayers
                    && entity instanceof PlayerEntity && entity != client.player))
            && d <= 4096.0;
    }

    private static void applyNameOffset(MatrixStack matrices, LivingEntity entity,
            LivingEntityRenderState state, float scale) {
        if (needsHigherOffset(entity, state)) {
            matrices.translate(0.0D, 9.0F * 1.15F * scale, 0.0D);
            double d = state.squaredDistanceToCamera;
            if (d < 100.0 && entity instanceof PlayerEntity
                    && entity.getWorld().getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME) != null) {
                matrices.translate(0.0D, 9.0F * 1.15F * scale, 0.0D);
            }
        }
    }

    private static boolean throughWalls(LivingEntity entity) {
        return HealthIndicatorsSettings.showThroughWalls
            && HealthIndicatorsTracker.isOkayToRenderThroughWalls(entity);
    }

    private static RenderLayer layer(Identifier texture, boolean seeThrough) {
        return seeThrough ? RenderLayer.getTextSeeThrough(texture) : RenderLayer.getText(texture);
    }

    private static int argb(float opacity) {
        int alpha = Math.max(0, Math.min(255, Math.round(opacity * 255.0F)));
        return (alpha << 24) | 0xFFFFFF;
    }

    private static void drawIcon(Matrix4f m, VertexConsumer vc, float x, float z, int color) {
        float size = 9.0F;
        vc.vertex(m, x, -size, z).color(color).texture(0.0F, 1.0F).light(FULL_LIGHT);
        vc.vertex(m, x - size, -size, z).color(color).texture(1.0F, 1.0F).light(FULL_LIGHT);
        vc.vertex(m, x - size, 0.0F, z).color(color).texture(1.0F, 0.0F).light(FULL_LIGHT);
        vc.vertex(m, x, 0.0F, z).color(color).texture(0.0F, 0.0F).light(FULL_LIGHT);
    }

    private static float zOffset(boolean empty, double squaredDistance, boolean seeThrough, double distanceFactor) {
        if (seeThrough) {
            return 0.0F;
        }
        float baseOffset = 0.01F;
        float distanceScale = 1.0F + (float) (Math.sqrt(squaredDistance) * distanceFactor);
        float scaled = baseOffset * distanceScale;
        return empty ? -scaled : scaled;
    }

    private static String statusPrefix(LivingEntity entity) {
        if (entity.hasStatusEffect(StatusEffects.WITHER)) return "withered_";
        if (entity.hasStatusEffect(StatusEffects.POISON)) return "poisoned_";
        if (entity.isFrozen()) return "frozen_";
        return "";
    }

    private static String hardcorePrefix(LivingEntity entity) {
        return entity.getWorld().getLevelProperties().isHardcore() ? "hardcore_" : "";
    }

    // ------------------------------------------------------------------ hearts

    private static void renderHearts(LivingEntity entity, LivingEntityRenderState state,
            MatrixStack matrices, VertexConsumerProvider consumers) {
        double d = state.squaredDistanceToCamera;
        int healthRed = MathHelper.ceil(entity.getHealth());
        int maxHealth = MathHelper.ceil(entity.getMaxHealth());
        int healthYellow = MathHelper.ceil(entity.getAbsorptionAmount());
        if (maxHealth <= 0) {
            return;
        }
        if (HealthIndicatorsSettings.percentage) {
            healthRed = MathHelper.ceil(((float) healthRed / maxHealth) * HealthIndicatorsSettings.percentMax);
            maxHealth = MathHelper.ceil(HealthIndicatorsSettings.percentMax);
        }
        int heartsRed = MathHelper.ceil(healthRed / 2.0F);
        boolean lastRedHalf = (healthRed & 1) == 1;
        int heartsNormal = MathHelper.ceil(maxHealth / 2.0F);
        int heartsYellow = MathHelper.ceil(healthYellow / 2.0F);
        boolean lastYellowHalf = (healthYellow & 1) == 1;
        int heartsTotal = heartsNormal + heartsYellow;

        int heartsPerRow = Math.max(1, HealthIndicatorsSettings.iconsPerRow);
        int pixelsTotal = Math.min(heartsTotal, heartsPerRow) * 8 + 1;
        float maxX = pixelsTotal / 2.0f;
        float scale = HealthIndicatorsSettings.size;
        double heartDensity = 50F - (Math.max(4F - Math.ceil((double) heartsTotal / heartsPerRow), -3F) * 5F);
        double h = 0;
        boolean seeThrough = throughWalls(entity);
        int color = argb(HealthIndicatorsSettings.opacity / 100.0F);
        var rotation = MinecraftClient.getInstance().gameRenderer.getCamera().getRotation();

        for (int drawingFilled = 0; drawingFilled < 2; drawingFilled++) {
            for (int heart = 0; heart < heartsTotal; heart++) {
                if (heart % heartsPerRow == 0) {
                    h = heart / heartDensity;
                }

                String icon;
                String effects = "";
                boolean empty;
                if (drawingFilled == 0) {
                    icon = "container";
                    empty = true;
                } else {
                    if (heart < heartsRed) {
                        icon = (heart == heartsRed - 1 && lastRedHalf) ? "half" : "full";
                        empty = false;
                        if (HealthIndicatorsSettings.heartEffects) {
                            effects = statusPrefix(entity) + hardcorePrefix(entity);
                        }
                    } else if (heart < heartsNormal) {
                        continue;
                    } else {
                        icon = (heart == heartsTotal - 1 && lastYellowHalf) ? "absorbing_half" : "absorbing_full";
                        empty = false;
                    }
                }

                matrices.push();
                matrices.translate(0, entity.getHeight() + 0.5f + h, 0);
                if (entity.hasStatusEffect(StatusEffects.REGENERATION) && HealthIndicatorsSettings.heartEffects) {
                    if ((int) (entity.age % Math.max(1.0F, entity.getMaxHealth())) == heart) {
                        matrices.translate(0.0D, 1.15F * scale, 0.0D);
                    }
                }
                applyNameOffset(matrices, entity, state, scale);
                matrices.multiply(rotation);
                matrices.scale(-scale, scale, scale);
                matrices.translate(0, HealthIndicatorsSettings.offset, 0);
                float x = maxX - (heart % heartsPerRow) * 8;

                Identifier texture = Identifier.of("minecraft",
                    "textures/gui/sprites/hud/heart/" + effects + icon + ".png");
                VertexConsumer vc = consumers.getBuffer(layer(texture, seeThrough));
                drawIcon(matrices.peek().getPositionMatrix(), vc, x, zOffset(empty, d, seeThrough, 1.0), color);
                matrices.pop();
            }
        }
    }

    // ------------------------------------------------------------------ number

    private static void renderNumber(LivingEntity entity, LivingEntityRenderState state,
            MatrixStack matrices, VertexConsumerProvider consumers) {
        String text = healthText(entity);
        boolean seeThrough = throughWalls(entity);
        float scale = HealthIndicatorsSettings.size;
        var rotation = MinecraftClient.getInstance().gameRenderer.getCamera().getRotation();

        matrices.push();
        matrices.translate(0, entity.getHeight() + 0.5f, 0);
        applyNameOffset(matrices, entity, state, scale);
        matrices.multiply(rotation);
        matrices.scale(scale, -scale, scale);
        matrices.translate(0, -HealthIndicatorsSettings.offset, 0);

        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        float x = -textRenderer.getWidth(text) / 2.0f;
        int alpha = Math.max(0, Math.min(255, HealthIndicatorsSettings.opacity * 255 / 100));
        int textColor = (HealthIndicatorsSettings.numberColor & 0x00FFFFFF) | (alpha << 24);

        textRenderer.draw(
            text,
            x,
            0.0F,
            textColor,
            HealthIndicatorsSettings.numberShadow,
            matrices.peek().getPositionMatrix(),
            consumers,
            seeThrough ? TextRenderer.TextLayerType.SEE_THROUGH : TextRenderer.TextLayerType.NORMAL,
            0,
            FULL_LIGHT
        );
        matrices.pop();
    }

    private static String healthText(LivingEntity entity) {
        int places = HealthIndicatorsSettings.decimals;
        float health = entity.getHealth();
        float maxHealth = entity.getMaxHealth();
        float absorption = entity.getAbsorptionAmount();
        if (HealthIndicatorsSettings.percentage) {
            float percentage = maxHealth <= 0 ? 0 : ((health + absorption) / maxHealth) * 100;
            return format(percentage, places) + " %";
        }
        return format(health + absorption, places) + " / " + format(maxHealth, places);
    }

    private static String format(float value, int places) {
        return String.format(Locale.ROOT, "%." + places + "f", value);
    }

    // ------------------------------------------------------------------ armor

    private static void renderArmorPoints(LivingEntity entity, LivingEntityRenderState state,
            MatrixStack matrices, VertexConsumerProvider consumers) {
        double d = state.squaredDistanceToCamera;
        int armor = MathHelper.ceil(entity.getArmor());
        if (armor == 0) {
            return;
        }
        int armorPoints = MathHelper.ceil(armor / 2.0F);
        boolean lastPointHalf = (armor & 1) == 1;
        int pointsTotal = 10;
        int pointsPerRow = Math.max(1, HealthIndicatorsSettings.iconsPerRow);
        int pixelsTotal = Math.min(pointsTotal, pointsPerRow) * 8 + 1;
        float maxX = pixelsTotal / 2.0f;
        float scale = HealthIndicatorsSettings.size;
        boolean seeThrough = throughWalls(entity);
        int color = argb(HealthIndicatorsSettings.opacity / 100.0F);
        var rotation = MinecraftClient.getInstance().gameRenderer.getCamera().getRotation();
        double h = 0;

        for (int drawingFilled = 0; drawingFilled < 2; drawingFilled++) {
            for (int point = 0; point < pointsTotal; point++) {
                if (point % pointsPerRow == 0) {
                    h = (scale * 10) * ((point / 2 + pointsPerRow - 1) / pointsPerRow);
                }
                String icon;
                boolean empty = drawingFilled == 0;
                if (empty) {
                    icon = "armor_empty";
                } else if (point < armorPoints) {
                    icon = (point == armorPoints - 1 && lastPointHalf) ? "armor_half" : "armor_full";
                } else {
                    continue;
                }

                matrices.push();
                int extraHeight = (int) (((entity.getMaxHealth() + entity.getAbsorptionAmount()) / 2 + pointsPerRow - 1) / pointsPerRow);
                matrices.translate(0, entity.getHeight() + 0.75f + (scale * 10) * (extraHeight - 1) + h, 0);
                applyNameOffset(matrices, entity, state, scale);
                matrices.multiply(rotation);
                matrices.scale(-scale, scale, scale);
                matrices.translate(0, HealthIndicatorsSettings.offset, 0);
                float x = maxX - (point % pointsPerRow) * 8;

                Identifier texture = Identifier.of("minecraft", "textures/gui/sprites/hud/" + icon + ".png");
                VertexConsumer vc = consumers.getBuffer(layer(texture, seeThrough));
                drawIcon(matrices.peek().getPositionMatrix(), vc, x, zOffset(empty, d, seeThrough, 0.001), color);
                matrices.pop();
            }
        }
    }
}
