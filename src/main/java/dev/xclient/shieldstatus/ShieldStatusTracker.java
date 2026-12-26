package dev.xclient.shieldstatus;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Remembers which players have a disabled shield (hit by an axe).
 * You: the normal item cooldown is used.
 * Other players: the shield-break sound (and, for older servers, entity
 * status 30) marks the nearest recently-blocking player as disabled.
 * An axe disables a shield for 100 ticks (5 seconds).
 * Based on Walksy's WalksyLib ShieldStateDataTracker (MIT License, see LICENSE-SHIELD-STATUS).
 */
public final class ShieldStatusTracker {
    private static final Logger LOGGER = LoggerFactory.getLogger("XClient ShieldStatus");
    private static final int COOLDOWN_TICKS = 100;
    // A player counts as "was blocking" if they held the shield up in the last 15 ticks.
    private static final int RECENT_BLOCK_TICKS = 15;
    // The sound is played at the victim's position; allow some network lag.
    private static final double SOUND_MATCH_RADIUS_SQ = 3.0 * 3.0;

    private static final Map<UUID, Integer> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Integer> LAST_BLOCKING_TICK = new HashMap<>();
    private static int currentTick;

    private ShieldStatusTracker() {}

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null || !ShieldStatusSettings.enabled) {
            COOLDOWNS.clear();
            LAST_BLOCKING_TICK.clear();
            currentTick = 0;
            return;
        }
        currentTick++;

        Set<UUID> present = new HashSet<>();
        for (PlayerEntity player : client.world.getPlayers()) {
            UUID id = player.getUuid();
            present.add(id);
            if (isBlockingWithShield(player)) {
                LAST_BLOCKING_TICK.put(id, currentTick);
            }
        }
        LAST_BLOCKING_TICK.keySet().retainAll(present);

        COOLDOWNS.replaceAll((id, ticks) -> ticks - 1);
        COOLDOWNS.values().removeIf(ticks -> ticks <= 0);
    }

    private static boolean isBlockingWithShield(PlayerEntity player) {
        return player.isUsingItem()
            && (player.getMainHandStack().isOf(Items.SHIELD) || player.getOffHandStack().isOf(Items.SHIELD));
    }

    /** Old-style message: the server says this player's shield was disabled. */
    public static void onShieldDisabled(PlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!ShieldStatusSettings.enabled || player == null) {
            return;
        }
        if (player == client.player) {
            // Your own shield uses the normal item cooldown.
            return;
        }
        LOGGER.info("Shield disabled (entity status 30): {}", player.getName().getString());
        COOLDOWNS.put(player.getUuid(), COOLDOWN_TICKS);
    }

    /** The server said exactly which entity made the shield-break sound. */
    public static void onShieldBreakSoundFromEntity(PlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!ShieldStatusSettings.enabled || player == null || player == client.player) {
            return;
        }
        LOGGER.info("Shield break sound from player: {}", player.getName().getString());
        COOLDOWNS.put(player.getUuid(), COOLDOWN_TICKS);
    }

    /** New-style: a shield-break sound was heard at this position. */
    public static void onShieldBreakSound(double x, double y, double z) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!ShieldStatusSettings.enabled || client.world == null || client.player == null) {
            return;
        }

        PlayerEntity victim = null;
        double best = SOUND_MATCH_RADIUS_SQ;
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player) {
                continue;
            }
            Integer last = LAST_BLOCKING_TICK.get(player.getUuid());
            if (last == null || currentTick - last > RECENT_BLOCK_TICKS) {
                continue;
            }
            double distance = player.squaredDistanceTo(x, y, z);
            if (distance <= best) {
                best = distance;
                victim = player;
            }
        }
        if (victim == null) {
            LOGGER.info("Shield break sound at {}, {}, {}: no player who was just blocking is near it", x, y, z);
            return;
        }
        // If the sound is closer to you than to that player, it was your own shield.
        if (client.player.squaredDistanceTo(x, y, z) < best) {
            return;
        }
        LOGGER.info("Shield break sound matched to player: {}", victim.getName().getString());
        COOLDOWNS.put(victim.getUuid(), COOLDOWN_TICKS);
    }

    public static boolean isCoolingDown(PlayerEntity player) {
        if (player == null) {
            return false;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (player == client.player) {
            return player.getItemCooldownManager().isCoolingDown(new ItemStack(Items.SHIELD));
        }
        return COOLDOWNS.containsKey(player.getUuid());
    }

    /** 1.0 = just disabled, 0.0 = ready again. */
    public static float cooldownProgress(PlayerEntity player) {
        if (player == null) {
            return 0.0F;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (player == client.player) {
            return player.getItemCooldownManager().getCooldownProgress(new ItemStack(Items.SHIELD), 0.0F);
        }
        int remaining = COOLDOWNS.getOrDefault(player.getUuid(), 0);
        return Math.max(0.0F, Math.min(1.0F, remaining / (float) COOLDOWN_TICKS));
    }
}
