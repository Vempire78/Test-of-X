package dev.xclient.armorhud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws the armor / held-item durability HUD. Uses only the DrawContext
 * calls XClient already uses, so it stays on the 1.21.5 API.
 */
public final class ArmorHudRenderer {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD,
        EquipmentSlot.CHEST,
        EquipmentSlot.LEGS,
        EquipmentSlot.FEET
    };

    // Reused every frame instead of allocating a new list (render thread only).
    private static final List<ItemStack> BUFFER = new ArrayList<>(7);

    private ArmorHudRenderer() {}

    public static void render(DrawContext context, MinecraftClient mc) {
        if (!ArmorHudSettings.enabled) return;
        PlayerEntity player = mc.player;
        if (player == null) return;

        List<ItemStack> stacks = collect(player);
        if (stacks.isEmpty()) return;
        if (ArmorHudSettings.reversed) {
            java.util.Collections.reverse(stacks);
        }

        int size = ArmorHudSettings.slotSize;
        int x = ArmorHudSettings.x;
        int y = ArmorHudSettings.y;
        boolean vertical = ArmorHudSettings.orientation == ArmorHudSettings.Orientation.VERTICAL;

        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                context.drawItem(stack, x, y);
                drawDurability(context, mc, stack, x, y, size);
                if (ArmorHudSettings.showWarning && isLow(stack)) {
                    context.fill(x, y + size - 1, x + size, y + size, 0xFFFF5555);
                }
            }
            if (vertical) {
                y += size;
            } else {
                x += size;
            }
        }
        // Do not keep item references alive between frames.
        stacks.clear();
    }

    private static List<ItemStack> collect(PlayerEntity player) {
        List<ItemStack> out = BUFFER;
        out.clear();
        if (ArmorHudSettings.showArmor) {
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                ItemStack stack = player.getEquippedStack(slot);
                if (keep(stack)) out.add(stack);
            }
        }
        if (ArmorHudSettings.showOffHand) {
            ItemStack off = player.getOffHandStack();
            if (keep(off)) out.add(off);
        }
        if (ArmorHudSettings.showMainHand) {
            ItemStack main = player.getMainHandStack();
            if (keep(main)) out.add(main);
        }
        return out;
    }

    private static boolean keep(ItemStack stack) {
        switch (ArmorHudSettings.visibility) {
            case ALWAYS:
                return true;
            case DAMAGED_ONLY:
                return stack.isDamageable() && isLow(stack);
            case NOT_EMPTY:
            default:
                return !stack.isEmpty();
        }
    }

    private static void drawDurability(DrawContext context, MinecraftClient mc, ItemStack stack, int x, int y, int size) {
        if (!stack.isDamageable()) return;
        int max = stack.getMaxDamage();
        int remaining = Math.max(0, max - stack.getDamage());
        int color = colorFor(remaining, max);

        switch (ArmorHudSettings.durabilityDisplay) {
            case NUMERIC:
                drawText(context, mc, Integer.toString(remaining), x + size, y + 4, color);
                break;
            case PERCENTAGE:
                int pct = max == 0 ? 0 : (int) Math.floor(remaining * 100.0 / max);
                drawText(context, mc, pct + "%", x + size, y + 4, color);
                break;
            case BAR:
                int barWidth = max == 0 ? 0 : Math.round((float) remaining / max * (size - 2));
                context.fill(x + 1, y + size - 2, x + 1 + size - 2, y + size - 1, 0xFF000000);
                context.fill(x + 1, y + size - 2, x + 1 + barWidth, y + size - 1, color);
                break;
            case NONE:
            default:
                break;
        }
    }

    private static boolean isLow(ItemStack stack) {
        if (!stack.isDamageable()) return false;
        int max = stack.getMaxDamage();
        int remaining = Math.max(0, max - stack.getDamage());
        if (remaining <= ArmorHudSettings.warnValue) return true;
        return max > 0 && remaining * 100.0 / max <= ArmorHudSettings.warnPercent;
    }

    private static int colorFor(int remaining, int max) {
        if (remaining <= 100) return 0xFFFF5555;
        if (remaining <= max / 2) return 0xFFFFFF55;
        return 0xFF55FF55;
    }

    private static void drawText(DrawContext context, MinecraftClient mc, String text, int x, int y, int color) {
        context.drawText(mc.textRenderer, text, x, y, color, true);
    }
}
