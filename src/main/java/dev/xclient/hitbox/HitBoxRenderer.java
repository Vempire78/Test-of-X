package dev.xclient.hitbox;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Draws entity hitboxes with its own light-weight pass (no F3+B needed, which matters on mobile).
 * Based on Combat Hitboxes+ by TrueWulf (Apache-2.0).
 *
 * Performance notes:
 *  - one loop over the world's entities per frame, early exits for distance / type / frustum
 *  - hard cap on drawn boxes (maxBoxes)
 *  - no per-box allocations except one Vec3d for the interpolated position
 *  - lines are batched, and only flushed when the line width changes
 */
public final class HitBoxRenderer {

    /** Read by HitBoxLineWidthMixin. 0 = not ours, use vanilla width. */
    public static float activeLineWidth = 0F;

    private static VertexConsumerProvider.Immediate buffers;
    private static VertexConsumer lines;
    private static float batchWidth = -1F;

    private HitBoxRenderer() {}

    public static void render(WorldRenderContext context) {
        if (!HitBoxSettings.enabled) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld world = mc.world;
        ClientPlayerEntity player = mc.player;
        if (world == null || player == null || context.camera() == null) {
            return;
        }
        if (!HitBoxWeaponFilter.allowed(player)) {
            return;
        }

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) {
            matrices = new MatrixStack();
        }
        buffers = mc.getBufferBuilders().getEntityVertexConsumers();
        lines = null;
        batchWidth = -1F;

        Vec3d cam = context.camera().getPos();
        float tickProgress = context.tickCounter().getTickProgress(false);
        Frustum frustum = HitBoxSettings.frustumCulling ? context.frustum() : null;
        double maxSq = HitBoxSettings.renderDistance * HitBoxSettings.renderDistance;
        boolean firstPerson = mc.options.getPerspective().isFirstPerson();
        Entity cameraEntity = mc.getCameraEntity();
        HitResult hit = mc.crosshairTarget;
        Entity targeted = hit instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;

        int drawn = 0;
        for (Entity entity : world.getEntities()) {
            if (drawn >= HitBoxSettings.maxBoxes) {
                break;
            }
            if (entity.isRemoved() || entity.isInvisible() || entity.isSpectator()) {
                continue;
            }
            if (entity == cameraEntity && firstPerson) {
                continue;
            }
            if (entity == player && !HitBoxSettings.showSelfThirdPerson) {
                continue;
            }
            if (!categoryAllowed(entity)) {
                continue;
            }
            if (player.squaredDistanceTo(entity) > maxSq) {
                continue;
            }
            if (frustum != null && !frustum.isVisible(entity.getBoundingBox().expand(2.5))) {
                continue;
            }

            Vec3d pos = entity.getLerpedPos(tickProgress);
            matrices.push();
            matrices.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);
            MatrixStack.Entry pose = matrices.peek();
            if (entity instanceof ProjectileEntity projectile) {
                drawProjectile(pose, mc, player, projectile);
            } else if (entity instanceof LivingEntity living) {
                drawLiving(pose, player, living, entity == targeted, tickProgress, pos);
            } else {
                drawOther(pose, player, entity, entity == targeted);
            }
            matrices.pop();
            drawn++;
        }

        flush();
        buffers = null;
    }

    private static boolean categoryAllowed(Entity entity) {
        if (entity instanceof ProjectileEntity) {
            if (entity instanceof FireworkRocketEntity && HitBoxSettings.hideFireworks) {
                return false;
            }
            return HitBoxSettings.showProjectiles || entity instanceof EnderPearlEntity && HitBoxSettings.pearlsEnabled;
        }
        if (entity instanceof PlayerEntity) {
            return HitBoxSettings.showPlayers;
        }
        if (entity instanceof LivingEntity) {
            return HitBoxSettings.showMobs;
        }
        return HitBoxSettings.showOthers;
    }

    // ---------------------------------------------------------------- drawing per type

    private static void drawProjectile(MatrixStack.Entry pose, MinecraftClient mc, ClientPlayerEntity player,
            ProjectileEntity projectile) {
        Box box = relativeBox(projectile);
        if (projectile instanceof EnderPearlEntity) {
            if (!HitBoxSettings.pearlsEnabled) {
                return;
            }
            Entity owner = projectile.getOwner();
            int color;
            if (owner == null) {
                if (!HitBoxSettings.pearlUnknown) {
                    return;
                }
                color = HitBoxSettings.pearlUnknownColor;
            } else if (owner == player) {
                if (!HitBoxSettings.pearlOwn) {
                    return;
                }
                color = HitBoxSettings.pearlOwnColor;
            } else {
                if (!HitBoxSettings.pearlOthers) {
                    return;
                }
                color = HitBoxSettings.pearlEnemyColor;
            }
            useWidth(HitBoxSettings.pearlLineWidth);
            drawBox(pose, box, color);
            return;
        }
        useWidth(HitBoxSettings.line1);
        drawBox(pose, box, HitBoxSettings.hitBoxColor);
    }

    private static void drawOther(MatrixStack.Entry pose, ClientPlayerEntity player, Entity entity, boolean targeted) {
        useWidth(HitBoxSettings.line1);
        boolean inRange = targeted && HitBoxSettings.highlightTarget && inRange(player, entity);
        drawBox(pose, relativeBox(entity), inRange ? HitBoxSettings.targetBoxColor : HitBoxSettings.hitBoxColor);
    }

    private static void drawLiving(MatrixStack.Entry pose, ClientPlayerEntity player, LivingEntity living,
            boolean targeted, float tickProgress, Vec3d lerpedPos) {
        boolean blocking = HitBoxSettings.shieldColorEnabled
            && (!HitBoxSettings.shieldOnlyTarget || targeted)
            && isShieldBlocking(living);

        float width = player.squaredDistanceTo(living) > HitBoxSettings.distFor2 * HitBoxSettings.distFor2
            ? HitBoxSettings.line2 : HitBoxSettings.line1;

        int color;
        if (blocking) {
            color = HitBoxSettings.shieldColor;
        } else if (targeted && HitBoxSettings.highlightTarget && living.hurtTime == 0 && inRange(player, living)) {
            color = HitBoxSettings.targetBoxColor;
        } else {
            color = HitBoxSettings.hitBoxColor;
        }

        Box box = relativeBox(living);

        if (HitBoxSettings.outlineEnabled) {
            useWidth(width * HitBoxSettings.outlineMultiplier);
            drawBox(pose, box, HitBoxSettings.outlineColor);
        }
        useWidth(width);
        drawBox(pose, box, color);

        double eye = living.getEyeY() - living.getY();

        if (HitBoxSettings.renderEyeHeight) {
            drawBox(pose, box.minX, box.minY + eye - 0.01, box.minZ,
                box.maxX, box.minY + eye + 0.01, box.maxZ, HitBoxSettings.eyeColor);
        }

        if (HitBoxSettings.renderLookDir) {
            drawLook(pose, living, tickProgress, eye);
        }

        if (HitBoxSettings.showVehicleSeat && living.getVehicle() != null) {
            double half = Math.min(living.getVehicle().getWidth(), living.getWidth()) / 2.0;
            drawBox(pose, -half, 0.0, -half, half, 0.0625, half, 0xFFFFFF00);
        }

        if (HitBoxSettings.showDragonParts && living instanceof EnderDragonEntity dragon) {
            drawDragonParts(pose, dragon, tickProgress, lerpedPos);
        }
    }

    private static void drawLook(MatrixStack.Entry pose, LivingEntity living, float tickProgress, double eye) {
        Vec3d view = living.getRotationVec(tickProgress);
        double len = HitBoxSettings.lookLength;
        double sx = 0.0, sy = eye, sz = 0.0;
        double ex = view.x * len, ey = eye + view.y * len, ez = view.z * len;
        int color = HitBoxSettings.lookColor;
        line(pose, sx, sy, sz, ex, ey, ez, color);

        if (HitBoxSettings.lineLookDir) {
            return;
        }
        // Small arrow head made of four short lines.
        double dx = view.x, dy = view.y, dz = view.z;
        double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dl < 1.0E-5) {
            return;
        }
        dx /= dl; dy /= dl; dz /= dl;
        // side = dir x up (or dir x X-axis when looking straight up/down)
        double ux = 0.0, uy = 1.0, uz = 0.0;
        if (Math.abs(dy) >= 0.99) {
            ux = 1.0; uy = 0.0;
        }
        double sdx = dy * uz - dz * uy;
        double sdy = dz * ux - dx * uz;
        double sdz = dx * uy - dy * ux;
        double sl = Math.sqrt(sdx * sdx + sdy * sdy + sdz * sdz);
        sdx /= sl; sdy /= sl; sdz /= sl;
        // realUp = side x dir
        double rx = sdy * dz - sdz * dy;
        double ry = sdz * dx - sdx * dz;
        double rz = sdx * dy - sdy * dx;
        double rl = Math.sqrt(rx * rx + ry * ry + rz * rz);
        rx /= rl; ry /= rl; rz /= rl;

        double bx = ex - dx * 0.45, by = ey - dy * 0.45, bz = ez - dz * 0.45;
        double o = 0.22;
        line(pose, ex, ey, ez, bx + sdx * o, by + sdy * o, bz + sdz * o, color);
        line(pose, ex, ey, ez, bx - sdx * o, by - sdy * o, bz - sdz * o, color);
        line(pose, ex, ey, ez, bx + rx * o, by + ry * o, bz + rz * o, color);
        line(pose, ex, ey, ez, bx - rx * o, by - ry * o, bz - rz * o, color);
    }

    private static void drawDragonParts(MatrixStack.Entry pose, EnderDragonEntity dragon, float tickProgress,
            Vec3d dragonPos) {
        for (EnderDragonPart part : dragon.getBodyParts()) {
            Vec3d partPos = part.getLerpedPos(tickProgress);
            double ox = partPos.x - dragonPos.x;
            double oy = partPos.y - dragonPos.y;
            double oz = partPos.z - dragonPos.z;
            Box b = part.getBoundingBox();
            drawBox(pose,
                b.minX - part.getX() + ox, b.minY - part.getY() + oy, b.minZ - part.getZ() + oz,
                b.maxX - part.getX() + ox, b.maxY - part.getY() + oy, b.maxZ - part.getZ() + oz,
                0xFF40FF00);
        }
    }

    // ---------------------------------------------------------------- helpers

    private static boolean inRange(ClientPlayerEntity player, Entity entity) {
        return entity.isAlive() && !entity.isSpectator() && player.canInteractWithEntity(entity, 1.1);
    }

    private static boolean isShieldBlocking(LivingEntity living) {
        return living.isBlocking() && living.getActiveItem().isOf(Items.SHIELD);
    }

    private static Box relativeBox(Entity entity) {
        return entity.getBoundingBox().offset(-entity.getX(), -entity.getY(), -entity.getZ());
    }

    /** Switches line width. Lines drawn so far are flushed with the old width first. */
    private static void useWidth(float width) {
        if (lines != null && width == batchWidth) {
            return;
        }
        flush();
        batchWidth = width;
        lines = buffers.getBuffer(RenderLayer.getLines());
    }

    private static void flush() {
        if (lines == null || buffers == null) {
            return;
        }
        activeLineWidth = batchWidth;
        try {
            buffers.draw(RenderLayer.getLines());
        } finally {
            activeLineWidth = 0F;
            lines = null;
        }
    }

    private static void drawBox(MatrixStack.Entry pose, Box b, int color) {
        drawBox(pose, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, color);
    }

    private static void drawBox(MatrixStack.Entry pose, double x0, double y0, double z0,
            double x1, double y1, double z1, int color) {
        float ax = (float) x0, ay = (float) y0, az = (float) z0;
        float bx = (float) x1, by = (float) y1, bz = (float) z1;
        // 4 edges along X
        edge(pose, ax, ay, az, bx, ay, az, 1, 0, 0, color);
        edge(pose, ax, by, az, bx, by, az, 1, 0, 0, color);
        edge(pose, ax, ay, bz, bx, ay, bz, 1, 0, 0, color);
        edge(pose, ax, by, bz, bx, by, bz, 1, 0, 0, color);
        // 4 edges along Y
        edge(pose, ax, ay, az, ax, by, az, 0, 1, 0, color);
        edge(pose, bx, ay, az, bx, by, az, 0, 1, 0, color);
        edge(pose, ax, ay, bz, ax, by, bz, 0, 1, 0, color);
        edge(pose, bx, ay, bz, bx, by, bz, 0, 1, 0, color);
        // 4 edges along Z
        edge(pose, ax, ay, az, ax, ay, bz, 0, 0, 1, color);
        edge(pose, bx, ay, az, bx, ay, bz, 0, 0, 1, color);
        edge(pose, ax, by, az, ax, by, bz, 0, 0, 1, color);
        edge(pose, bx, by, az, bx, by, bz, 0, 0, 1, color);
    }

    private static void edge(MatrixStack.Entry pose, float x0, float y0, float z0, float x1, float y1, float z1,
            float nx, float ny, float nz, int color) {
        lines.vertex(pose, x0, y0, z0).color(color).normal(pose, nx, ny, nz);
        lines.vertex(pose, x1, y1, z1).color(color).normal(pose, nx, ny, nz);
    }

    private static void line(MatrixStack.Entry pose, double x0, double y0, double z0,
            double x1, double y1, double z1, int color) {
        double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-5) {
            return;
        }
        edge(pose, (float) x0, (float) y0, (float) z0, (float) x1, (float) y1, (float) z1,
            (float) (dx / len), (float) (dy / len), (float) (dz / len), color);
    }
}
