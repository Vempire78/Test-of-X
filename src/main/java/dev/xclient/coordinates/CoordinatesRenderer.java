package dev.xclient.coordinates;

import java.util.Locale;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

/**
 * Draws the Coordinates HUD.
 *
 * Built to stay light on phones:
 *  - strings are rebuilt only when the displayed numbers change, not every frame
 *  - no Text objects are created per frame (String overload of drawText)
 *  - no background boxes or extra textures, just text
 */
public final class CoordinatesRenderer {

    public static final int LINE_HEIGHT = 10;

    // Index 0 = yaw 0 = facing south, then clockwise: S, SW, W, NW, N, NE, E, SE.
    private static final String[] DIRECTION = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
    // Facing sign on each axis: east is +X, west is -X, south is +Z, north is -Z.
    private static final String[] X_SIGN = {"", "-", "-", "-", "", "+", "+", "+"};
    private static final String[] Z_SIGN = {"+", "+", "", "-", "-", "-", "", "+"};

    private static final int SIGN_GAP = 8;

    // Default preset cache (tenths of a block).
    private static long defX = Long.MIN_VALUE;
    private static long defY = Long.MIN_VALUE;
    private static long defZ = Long.MIN_VALUE;
    private static String defText = "";

    // Lunar preset cache.
    private static int lunX = Integer.MIN_VALUE;
    private static int lunY = Integer.MIN_VALUE;
    private static int lunZ = Integer.MIN_VALUE;
    private static String lunXText = "";
    private static String lunYText = "";
    private static String lunZText = "";
    private static int lunSignColumn;

    private CoordinatesRenderer() {}

    public static void render(DrawContext context, MinecraftClient mc, int x, int y, int color) {
        if (mc.player == null) {
            return;
        }
        if (CoordinatesSettings.preset == CoordinatesSettings.Preset.LUNAR) {
            renderLunar(context, mc, x, y, color);
        } else {
            renderDefault(context, mc, x, y, color);
        }
    }

    /** Number of text lines the current preset uses (for the HUD editor hit box). */
    public static int lines() {
        return CoordinatesSettings.preset == CoordinatesSettings.Preset.LUNAR ? 3 : 1;
    }

    /** Approximate width of the current preset (for the HUD editor hit box). */
    public static int width() {
        return CoordinatesSettings.preset == CoordinatesSettings.Preset.LUNAR ? 90 : 120;
    }

    /** Sample drawn inside the HUD editor so the preset can be positioned. */
    public static void renderPreview(DrawContext context, TextRenderer font, int x, int y, int color) {
        if (CoordinatesSettings.preset == CoordinatesSettings.Preset.LUNAR) {
            int signColumn = font.getWidth("Z: -1454") + SIGN_GAP;
            context.drawText(font, "X: 2381", x, y, color, true);
            context.drawText(font, "+", x + signColumn, y, color, true);
            context.drawText(font, "Y: 5", x, y + LINE_HEIGHT, color, true);
            context.drawText(font, "SE", x + signColumn, y + LINE_HEIGHT, color, true);
            context.drawText(font, "Z: -1454", x, y + 2 * LINE_HEIGHT, color, true);
            context.drawText(font, "+", x + signColumn, y + 2 * LINE_HEIGHT, color, true);
        } else {
            context.drawText(font, "XYZ: 120.0 64.0 -35.0", x, y, color, true);
        }
    }

    // ---- Default preset: the original one-line display, unchanged ----

    private static void renderDefault(DrawContext context, MinecraftClient mc, int x, int y, int color) {
        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();
        long tx = Math.round(px * 10.0);
        long ty = Math.round(py * 10.0);
        long tz = Math.round(pz * 10.0);

        if (tx != defX || ty != defY || tz != defZ) {
            defX = tx;
            defY = ty;
            defZ = tz;
            defText = String.format(Locale.ROOT, "XYZ: %.1f %.1f %.1f", px, py, pz);
        }
        context.drawText(mc.textRenderer, defText, x, y, color, true);
    }

    // ---- Lunar preset ----

    private static void renderLunar(DrawContext context, MinecraftClient mc, int x, int y, int color) {
        TextRenderer font = mc.textRenderer;
        int bx = mc.player.getBlockX();
        int by = mc.player.getBlockY();
        int bz = mc.player.getBlockZ();

        if (bx != lunX || by != lunY || bz != lunZ) {
            lunX = bx;
            lunY = by;
            lunZ = bz;
            lunXText = "X: " + bx;
            lunYText = "Y: " + by;
            lunZText = "Z: " + bz;
            int widest = Math.max(font.getWidth(lunXText),
                Math.max(font.getWidth(lunYText), font.getWidth(lunZText)));
            lunSignColumn = widest + SIGN_GAP;
        }

        float yaw = mc.player.getYaw();
        int dir = MathHelper.floor((yaw % 360.0F + 360.0F) % 360.0F / 45.0F + 0.5F) & 7;

        int signX = x + lunSignColumn;
        context.drawText(font, lunXText, x, y, color, true);
        context.drawText(font, lunYText, x, y + LINE_HEIGHT, color, true);
        context.drawText(font, lunZText, x, y + 2 * LINE_HEIGHT, color, true);

        String xs = X_SIGN[dir];
        if (!xs.isEmpty()) {
            context.drawText(font, xs, signX, y, color, true);
        }
        context.drawText(font, DIRECTION[dir], signX, y + LINE_HEIGHT, color, true);
        String zs = Z_SIGN[dir];
        if (!zs.isEmpty()) {
            context.drawText(font, zs, signX, y + 2 * LINE_HEIGHT, color, true);
        }
    }
                         }
