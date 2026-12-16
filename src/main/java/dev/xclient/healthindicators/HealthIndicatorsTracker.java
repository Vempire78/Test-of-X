package dev.xclient.healthindicators;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Decides which entities get a health indicator. Ported from Health Indicators' RenderTracker.
 */
public final class HealthIndicatorsTracker {

    private static final ConcurrentHashMap<UUID, Integer> UUIDS = new ConcurrentHashMap<>();
    private static boolean afterAttackSeen = false;

    private HealthIndicatorsTracker() {}

    public static void tick(MinecraftClient client) {
        if (!HealthIndicatorsSettings.enabled
                || (!HealthIndicatorsSettings.showIndicators && !HealthIndicatorsSettings.showArmor)) {
            if (!UUIDS.isEmpty()) {
                UUIDS.clear();
            }
            return;
        }
        if (client.player == null || client.world == null) {
            return;
        }

        Set<UUID> present = new HashSet<>();
        for (Entity entity : client.world.getEntities()) {
            present.add(entity.getUuid());
            if (entity instanceof LivingEntity living
                    && satisfiesAdvancedCriteria(client.player, living)
                    && satisfiesList(living)) {
                addToUuids(living);
            } else {
                UUIDS.remove(entity.getUuid());
            }
        }

        // Count down the timers and drop entities that left the world.
        Iterator<Map.Entry<UUID, Integer>> iterator = UUIDS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = iterator.next();
            entry.setValue(entry.getValue() - 1);
            if (entry.getValue() <= 0 || !present.contains(entry.getKey())) {
                iterator.remove();
            }
        }
        if (UUIDS.size() >= 1536) {
            UUIDS.clear();
        }

        if (HealthIndicatorsSettings.afterAttack != afterAttackSeen) {
            UUIDS.clear();
            afterAttackSeen = HealthIndicatorsSettings.afterAttack;
        }
    }

    /** Called from the damage mixin when a living entity is hurt. */
    public static void onDamage(DamageSource source, LivingEntity entity) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!HealthIndicatorsSettings.enabled || client.player == null) {
            return;
        }
        if (source.getAttacker() instanceof PlayerEntity
                && HealthIndicatorsSettings.afterAttack
                && isEntityTypeAllowed(entity, client.player)
                && satisfiesList(entity)) {
            if (!addToUuids(entity)) {
                UUIDS.replace(entity.getUuid(), HealthIndicatorsSettings.timeAfterHit * 20);
            }
        }
    }

    private static boolean addToUuids(LivingEntity entity) {
        if (!UUIDS.containsKey(entity.getUuid())) {
            UUIDS.put(entity.getUuid(),
                HealthIndicatorsSettings.afterAttack ? HealthIndicatorsSettings.timeAfterHit * 20 : 2400);
            return true;
        }
        return false;
    }

    public static boolean isTracked(LivingEntity entity) {
        return UUIDS.containsKey(entity.getUuid());
    }

    private static boolean overridePlayers(ClientPlayerEntity player, LivingEntity entity) {
        return (HealthIndicatorsSettings.overridePlayers && entity instanceof PlayerEntity && entity != player)
            || (entity == player && HealthIndicatorsSettings.self);
    }

    private static boolean isEntityTypeAllowed(LivingEntity entity, PlayerEntity self) {
        if (!HealthIndicatorsSettings.passiveMobs && entity instanceof PassiveEntity) return false;
        if (!HealthIndicatorsSettings.hostileMobs && entity instanceof Monster) return false;
        if (!HealthIndicatorsSettings.players && entity instanceof PlayerEntity) return false;
        if (!HealthIndicatorsSettings.self && entity == self) return false;
        return true;
    }

    private static boolean satisfiesAdvancedCriteria(ClientPlayerEntity player, LivingEntity entity) {
        if (overridePlayers(player, entity)) return true;

        if (!isEntityTypeAllowed(entity, player)) return false;
        if (HealthIndicatorsSettings.afterAttack && !UUIDS.containsKey(entity.getUuid())) return false;
        if (HealthIndicatorsSettings.damagedOnly
                && (entity.getHealth() == entity.getMaxHealth()
                    || entity.getHealth() > entity.getMaxHealth() * ((float) HealthIndicatorsSettings.maxHealthPercentage / 100))
                && entity.getAbsorptionAmount() <= 0) {
            return false;
        }
        if (HealthIndicatorsSettings.lookingAt && !isTargeted(entity)) return false;
        if (HealthIndicatorsSettings.withinDistance && entity.distanceTo(player) > HealthIndicatorsSettings.distance) return false;

        return !isInvalid(entity);
    }

    private static boolean satisfiesList(LivingEntity entity) {
        if (!HealthIndicatorsSettings.blacklist) {
            if (HealthIndicatorsSettings.list.isEmpty()) return true;
            if (HealthIndicatorsSettings.list.contains("minecraft:player") && entity instanceof PlayerEntity) return true;
        }
        boolean anyMatch = false;
        for (String s : HealthIndicatorsSettings.list) {
            if (matches(s, entity)) {
                anyMatch = true;
                break;
            }
        }
        return HealthIndicatorsSettings.blacklist ? !anyMatch : anyMatch;
    }

    private static boolean matches(String entry, LivingEntity entity) {
        if (entity instanceof PlayerEntity) {
            return entry.equals(entity.getName().getString());
        }
        return entry.equals(EntityType.getId(entity.getType()).toString());
    }

    /** True when the crosshair (within the configured reach) is on this entity. */
    public static boolean isTargeted(LivingEntity target) {
        MinecraftClient client = MinecraftClient.getInstance();
        Entity camera = client.getCameraEntity();
        if (camera == null || target == camera) {
            return false;
        }
        double reach = HealthIndicatorsSettings.reach;
        Vec3d start = camera.getCameraPosVec(1.0F);
        Vec3d dir = camera.getRotationVec(1.0F);

        double maxDist = reach;
        HitResult blockHit = camera.raycast(reach, 1.0F, false);
        if (blockHit.getType() != HitResult.Type.MISS) {
            maxDist = Math.sqrt(blockHit.getPos().squaredDistanceTo(start));
        }
        if (target.isSpectator() || !target.canHit()) {
            return false;
        }
        Vec3d end = start.add(dir.x * maxDist, dir.y * maxDist, dir.z * maxDist);
        Box box = target.getBoundingBox().expand(target.getTargetingMargin());
        return box.contains(start) || box.raycast(start, end).isPresent();
    }

    public static boolean isOkayToRenderThroughWalls(LivingEntity entity) {
        return isTargeted(entity) && !(entity instanceof PlayerEntity);
    }

    private static boolean isInvalid(Entity entity) {
        MinecraftClient client = MinecraftClient.getInstance();
        return entity == null
            || !entity.isAlive()
            || !(entity instanceof LivingEntity)
            || client.player == null
            || client.player.getVehicle() == entity
            || entity.isInvisibleTo(client.player);
    }
}
