package dev.xclient.shieldstatus;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Works out which colour a shield should be drawn in.
 * Based on Walksy's ShieldStatus (MIT License, see LICENSE-SHIELD-STATUS).
 */
public final class ShieldStatusRender {
    public static final int NO_TINT = 0;

    // Which entity each render state was filled from.
    private static final Map<LivingEntityRenderState, Integer> OWNERS = new WeakHashMap<>();
    // Set while a living entity (for example another player) is being drawn.
    // Null means first-person hand or inventory: the shield is yours.
    private static LivingEntityRenderState renderingState;
    private static volatile ModelPart[] shieldParts = new ModelPart[0];

    private ShieldStatusRender() {}

    public static void rememberOwner(LivingEntityRenderState state, int entityId) {
        if (!ShieldStatusSettings.enabled) {
            return;
        }
        OWNERS.put(state, entityId);
    }

    public static void beginEntity(LivingEntityRenderState state) {
        renderingState = ShieldStatusSettings.enabled ? state : null;
    }

    public static void endEntity() {
        renderingState = null;
    }

    /** Remembers the two shield model parts so only they get tinted. */
    public static void captureParts(ModelPart root) {
        try {
            ModelPart plate = root.getChild("plate");
            ModelPart handle = root.getChild("handle");
            ModelPart[] old = shieldParts;
            int keep = Math.min(old.length, 6);
            ModelPart[] next = new ModelPart[keep + 2];
            System.arraycopy(old, old.length - keep, next, 0, keep);
            next[keep] = plate;
            next[keep + 1] = handle;
            shieldParts = next;
        } catch (RuntimeException ignored) {
            // Part names did not match: shields simply stay untinted.
        }
    }

    public static boolean isShieldPart(ModelPart part) {
        for (ModelPart candidate : shieldParts) {
            if (candidate == part) {
                return true;
            }
        }
        return false;
    }

    /** Returns an ARGB colour, or NO_TINT when the shield should look normal. */
    public static int tintColor() {
        if (!ShieldStatusSettings.enabled) {
            return NO_TINT;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) {
            return NO_TINT;
        }

        PlayerEntity owner = client.player;
        LivingEntityRenderState state = renderingState;
        if (state != null) {
            Integer id = OWNERS.get(state);
            if (id == null) {
                return NO_TINT;
            }
            Entity entity = client.world.getEntityById(id);
            if (!(entity instanceof PlayerEntity other)) {
                return NO_TINT;
            }
            owner = other;
        }

        boolean self = owner == client.player;
        boolean shown = switch (ShieldStatusSettings.shownPlayers) {
            case ALL -> true;
            case SELF_ONLY -> self;
            case OTHERS_ONLY -> !self;
        };
        if (!shown) {
            return NO_TINT;
        }

        boolean disabled = ShieldStatusTracker.isCoolingDown(owner);
        int rgb;
        if (ShieldStatusSettings.interpolate) {
            float progress = disabled ? ShieldStatusTracker.cooldownProgress(owner) : 0.0F;
            rgb = lerpRgb(ShieldStatusSettings.enabledColor, ShieldStatusSettings.disabledColor, progress);
        } else {
            rgb = disabled ? ShieldStatusSettings.disabledColor : ShieldStatusSettings.enabledColor;
        }
        return 0xFF000000 | (rgb & 0xFFFFFF);
    }

    private static int lerpRgb(int from, int to, float t) {
        float clamped = Math.max(0.0F, Math.min(1.0F, t));
        int r = lerpChannel((from >> 16) & 0xFF, (to >> 16) & 0xFF, clamped);
        int g = lerpChannel((from >> 8) & 0xFF, (to >> 8) & 0xFF, clamped);
        int b = lerpChannel(from & 0xFF, to & 0xFF, clamped);
        return (r << 16) | (g << 8) | b;
    }

    private static int lerpChannel(int a, int b, float t) {
        return Math.round(a + (b - a) * t);
    }
}
