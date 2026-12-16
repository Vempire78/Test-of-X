package dev.xclient.nofriendlyfire;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

/**
 * Near-tracking compass. Shows in the action bar:
 *   (1) Name is nearby! arrow, Other1, Other2          (green number = protected players nearby)
 *   Name is nearby! arrow | 3 more players found!      (3 or more others: just a count)
 * The arrow points to the nearest player that is NOT on your protected list.
 * Protected players are only counted, their location is never shown.
 *
 * Independent XClient implementation, written from the public description and screenshots.
 */
public final class NoFriendlyFireCompass {

    /** Arrows for 8 directions: ahead, ahead-right, right, behind-right, behind, behind-left, left, ahead-left. */
    private static final String[] ARROWS = {
        "\u2191", "\u2197", "\u2192", "\u2198", "\u2193", "\u2199", "\u2190", "\u2196"
    };

    /** Up to this many other players are listed by name, more are only counted. */
    private static final int MAX_LISTED_NAMES = 2;

    private static int holdTicks;
    private static int counter;

    private NoFriendlyFireCompass() {}

    /** Pauses the compass for a moment so another action-bar message can be read. */
    public static void holdMessage(int ticks) {
        holdTicks = Math.max(holdTicks, ticks);
    }

    public static void tick(MinecraftClient client) {
        if (holdTicks > 0) {
            holdTicks--;
            return;
        }
        if (!NoFriendlyFireSettings.enabled || !NoFriendlyFireSettings.compass
                || client.player == null || client.world == null || client.inGameHud == null) {
            return;
        }
        if (++counter % 2 != 0) {
            return;
        }

        List<AbstractClientPlayerEntity> others = new ArrayList<>();
        int protectedNearby = 0;
        for (AbstractClientPlayerEntity other : client.world.getPlayers()) {
            if (other == client.player || other.isSpectator()) {
                continue;
            }
            if (NoFriendlyFireSettings.isFriend(other.getName().getString())) {
                protectedNearby++;
            } else {
                others.add(other);
            }
        }
        if (protectedNearby == 0 && others.isEmpty()) {
            return;
        }

        others.sort(Comparator.comparingDouble(p -> p.squaredDistanceTo(client.player)));

        MutableText text = Text.empty();
        if (protectedNearby > 0) {
            text.append(Text.literal("(" + protectedNearby + ")" + (others.isEmpty() ? "" : " "))
                .formatted(Formatting.GREEN));
        }
        if (!others.isEmpty()) {
            AbstractClientPlayerEntity nearest = others.get(0);
            MutableText red = Text.literal(nearest.getName().getString() + " is nearby! " + arrowTo(client, nearest));
            int more = others.size() - 1;
            if (more > 0 && more <= MAX_LISTED_NAMES) {
                for (int i = 1; i < others.size(); i++) {
                    red.append(", " + others.get(i).getName().getString());
                }
            } else if (more > MAX_LISTED_NAMES) {
                red.append(" | " + more + " more players found!");
            }
            text.append(red.formatted(Formatting.RED));
        }
        client.inGameHud.setOverlayMessage(text, false);
    }

    private static String arrowTo(MinecraftClient client, AbstractClientPlayerEntity target) {
        double dx = target.getX() - client.player.getX();
        double dz = target.getZ() - client.player.getZ();
        float yawToTarget = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float relative = MathHelper.wrapDegrees(yawToTarget - client.player.getYaw());
        int index = Math.floorMod(Math.round(relative / 45.0F), 8);
        return ARROWS[index];
    }
                                                                                                    }
