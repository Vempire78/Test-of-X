package dev.xclient.shield;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import dev.xclient.XClient;
import dev.xclient.mixin.ShieldLivingEntityAccess;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.client.world.ClientWorld;

/**
 * Client-side port of the remote shield-use tracking used by Shield Fixes.
 * The server's synced using-item flag is used as the source of truth; no
 * client-side packet spoofing or server dependency is introduced.
 */
public final class ShieldFixesController {
    private static final int IDLE_USE_TIME = 72_000;
    private static final int REQUIRED_USE_TICKS = 5;
    private static final Map<UUID, Integer> SHIELD_USE_TICKS = new HashMap<>();

    private ShieldFixesController() {}

    public static void tick(ClientWorld world, PlayerEntity localPlayer) {
        if (world == null || localPlayer == null || !XClient.isShieldFixesEnabled()) {
            SHIELD_USE_TICKS.clear();
            return;
        }

        Set<UUID> present = new HashSet<>();
        for (PlayerEntity player : world.getPlayers()) {
            UUID id = player.getUuid();
            present.add(id);

            if (player == localPlayer || !player.isUsingItem() || !isHoldingUsableShield(player)) {
                SHIELD_USE_TICKS.remove(id);
                continue;
            }

            int ticks = SHIELD_USE_TICKS.merge(id, 1, Integer::sum);
            Hand hand = shieldHand(player);
            ItemStack shield = player.getStackInHand(hand);

            // The use-item flag is synchronized, but some remote shield states
            // arrive without the matching active stack/use timer. Restore those
            // two client render fields once, then keep the use timer alive.
            ShieldLivingEntityAccess access = (ShieldLivingEntityAccess) player;
            if (!access.xclient$getActiveItemStack().isOf(Items.SHIELD)) {
                access.xclient$setActiveItemStack(shield);
            }
            access.xclient$setItemUseTimeLeft(Math.max(1, IDLE_USE_TIME - ticks));
        }
        SHIELD_USE_TICKS.keySet().retainAll(present);
    }

    public static boolean isUsingShield(PlayerEntity player, boolean factorDelay) {
        if (player == null || !player.isUsingItem() || !isHoldingUsableShield(player)) {
            return false;
        }
        if (!factorDelay) {
            return true;
        }
        return SHIELD_USE_TICKS.getOrDefault(player.getUuid(), 0) >= REQUIRED_USE_TICKS;
    }

    public static boolean isHoldingUsableShield(PlayerEntity player) {
        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();
        boolean holding = main.isOf(Items.SHIELD) || off.isOf(Items.SHIELD);
        return holding;
    }

    private static Hand shieldHand(PlayerEntity player) {
        return player.getMainHandStack().isOf(Items.SHIELD) ? Hand.MAIN_HAND : Hand.OFF_HAND;
    }

    public static boolean factorDelay() {
        return XClient.config().shieldFactorDelay;
    }
}
