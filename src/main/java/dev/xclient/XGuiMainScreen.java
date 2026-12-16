package dev.xclient;

import java.net.URI;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/**
 * XGui hub opened by Right Shift. Shows the XClient logo and two entries:
 * Mods (the module list) and HUD (drag modules on screen).
 * Bottom-left: YouTube banner (16:9) that opens the channel. Bottom-right: credit.
 * Top-left X button enables banner edit mode: drag to move, drag the
 * bottom-right corner to resize. Position and width are saved to the config.
 */
public final class XGuiMainScreen extends Screen {

    private static final Identifier LOGO = Identifier.of("xclient", "textures/gui/logo.png");
    private static final int LOGO_W = 1270;
    private static final int LOGO_H = 1239;
    private static final int DRAW_W = 120;
    private static final int DRAW_H = DRAW_W * LOGO_H / LOGO_W;

    private static final String YOUTUBE_URL = "https://youtube.com/@pojavxjozo?si=nhK1PfiBfAezAI8s";
    private static final String DISCORD_URL = "https://discord.gg/Hm5dshxSZJ";
    private static final String CREDIT = "Client made by PojavXJozo";

    // Banner is 16:9, matching the supplied source image (1536x864).
    private static final int BANNER_SRC_W = 1536;
    private static final int BANNER_SRC_H = 864;
    private static final int BANNER_DEFAULT_W = 240;
    private static final int BANNER_MIN_W = 120;
    private static final int BANNER_MAX_W = 480;
    private static final Identifier BANNER = Identifier.of("xclient", "textures/gui/youtube_banner.png");
    private static final Identifier DISCORD_BANNER = Identifier.of("xclient", "textures/gui/discord_banner.png");

    private static final int EDIT_BTN_X = 4;
    private static final int EDIT_BTN_Y = 4;
    private static final int EDIT_BTN_SIZE = 14;
    private static final int HANDLE_SIZE = 8;

    private final ModuleManager modules;
    private final XClientConfig config;

    // Banner placement. bannerY < 0 means "default: bottom-left, 8 px margin".
    private int bannerX = 8;
    private int bannerY = -1;
    private int bannerW = BANNER_DEFAULT_W;

    private boolean editMode;
    private boolean draggingBanner;
    private boolean resizingBanner;
    private int dragOffsetX;
    private int dragOffsetY;

    public XGuiMainScreen(ModuleManager modules, XClientConfig config) {
        super(Text.literal("XGui"));
        this.modules = modules;
        this.config = config;
        loadBannerSettings();
    }

    private int bannerH() {
        return bannerW * BANNER_SRC_H / BANNER_SRC_W;
    }

    private void loadBannerSettings() {
        bannerX = parseInt("banner.x", 8);
        bannerY = parseInt("banner.y", -1);
        bannerW = Math.max(BANNER_MIN_W,
            Math.min(BANNER_MAX_W, parseInt("banner.size", BANNER_DEFAULT_W)));
    }

    private int parseInt(String key, int fallback) {
        try {
            return Integer.parseInt(config.values.getProperty(key, Integer.toString(fallback)).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void saveBannerSettings() {
        config.values.setProperty("banner.x", Integer.toString(bannerX));
        config.values.setProperty("banner.y", Integer.toString(bannerY));
        config.values.setProperty("banner.size", Integer.toString(bannerW));
        config.save();
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int logoY = logoTop();
        int btnY = logoY + DRAW_H + 16;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Mods"),
            button -> client.setScreen(new XClientScreen(modules, config))
        ).dimensions(cx - 110, btnY, 220, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("HUD"),
            button -> client.setScreen(new HudEditorScreen(config, this))
        ).dimensions(cx - 110, btnY + 26, 220, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Close"),
            button -> close()
        ).dimensions(cx - 110, btnY + 52, 220, 20).build());
    }

    private int logoTop() {
        return Math.max(8, height / 2 - (DRAW_H + 90) / 2);
    }

    private int currentBannerY() {
        return bannerY < 0 ? height - bannerH() - 8 : bannerY;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        // Logo is drawn AFTER super.render so the background blur cannot touch it.
        context.drawTexture(
            RenderLayer::getGuiTextured,
            LOGO,
            width / 2 - DRAW_W / 2, logoTop(),
            0.0F, 0.0F,
            DRAW_W, DRAW_H,
            LOGO_W, LOGO_H,
            LOGO_W, LOGO_H
        );

        renderBanner(context, mouseX, mouseY);
        renderEditButton(context, mouseX, mouseY);

        if (editMode) {
            context.drawText(textRenderer,
                "Drag banner to move  •  drag corner to resize  •  X to finish",
                EDIT_BTN_X + EDIT_BTN_SIZE + 6, EDIT_BTN_Y + 3, 0xFFFFFFFF, true);
        }

        int creditWidth = textRenderer.getWidth(CREDIT);
        context.drawText(textRenderer, CREDIT,
            width - creditWidth - 8, height - 18, 0xFFB8C4D6, true);
    }

    private void renderEditButton(DrawContext context, int mouseX, int mouseY) {
        boolean hovered = isInEditButton(mouseX, mouseY);
        int bg = editMode ? 0xFF79B8FF : (hovered ? 0xFF3A4556 : 0xAA141924);
        int x = EDIT_BTN_X;
        int y = EDIT_BTN_Y;
        int s = EDIT_BTN_SIZE;
        context.fill(x, y, x + s, y + s, bg);
        context.fill(x, y, x + s, y + 1, 0xFFFFFFFF);
        context.fill(x, y + s - 1, x + s, y + s, 0xFFFFFFFF);
        context.fill(x, y, x + 1, y + s, 0xFFFFFFFF);
        context.fill(x + s - 1, y, x + s, y + s, 0xFFFFFFFF);
        int textW = textRenderer.getWidth("X");
        context.drawText(textRenderer, "X",
            x + (s - textW) / 2, y + 3, 0xFFFFFFFF, true);
    }

    private void renderBanner(DrawContext context, int mouseX, int mouseY) {
        int x = bannerX;
        int y = currentBannerY();
        int w = bannerW;
        int h = bannerH();
        boolean hovered = isInBanner(mouseX, mouseY);

        // Soft white glow: several outline rings that fade outward.
        int[] glowAlpha = {0x55, 0x33, 0x1E, 0x0E};
        for (int i = 0; i < glowAlpha.length; i++) {
            int g = i + 1;
            int c = (glowAlpha[i] << 24) | 0xFFFFFF;
            context.fill(x - g, y - g, x + w + g, y - g + 1, c);
            context.fill(x - g, y + h + g - 1, x + w + g, y + h + g, c);
            context.fill(x - g, y - g, x - g + 1, y + h + g, c);
            context.fill(x + w + g - 1, y - g, x + w + g, y + h + g, c);
        }

        // Alternate the YouTube and Discord banners every 5 seconds.
        // Each banner uses 1 s fade-in, 3 s fully visible, and 1 s fade-out.
        long now = System.currentTimeMillis();
        long cycle = now / 5000L;
        float t = (now % 5000L) / 1000.0F;
        boolean showDiscord = (cycle & 1L) == 1L;
        Identifier activeBanner = showDiscord ? DISCORD_BANNER : BANNER;

        context.drawTexture(
            RenderLayer::getGuiTextured,
            activeBanner,
            x, y,
            0.0F, 0.0F,
            w, h,
            BANNER_SRC_W, BANNER_SRC_H,
            BANNER_SRC_W, BANNER_SRC_H
        );

        // Smoothstep easing avoids abrupt changes while keeping the exact timing.
        float alpha;
        if (t < 1.0F) {
            float progress = t;
            alpha = progress * progress * (3.0F - 2.0F * progress);
        } else if (t < 4.0F) {
            alpha = 1.0F;
        } else {
            float progress = t - 4.0F;
            float eased = progress * progress * (3.0F - 2.0F * progress);
            alpha = 1.0F - eased;
        }
        int darkAlpha = Math.round((1.0F - alpha) * 255.0F) & 0xFF;
        if (darkAlpha > 0) {
            context.fill(x, y, x + w, y + h, (darkAlpha << 24));
        }

        if (hovered && !editMode) {
            context.fill(x, y, x + w, y + h, 0x22FFFFFF);
        }

        // Solid white outline (2 px).
        int white = 0xFFFFFFFF;
        context.fill(x - 2, y - 2, x + w + 2, y, white);
        context.fill(x - 2, y + h, x + w + 2, y + h + 2, white);
        context.fill(x - 2, y, x, y + h, white);
        context.fill(x + w, y, x + w + 2, y + h, white);

        if (editMode) {
            int hx = x + w - HANDLE_SIZE / 2;
            int hy = y + h - HANDLE_SIZE / 2;
            context.fill(hx, hy, hx + HANDLE_SIZE, hy + HANDLE_SIZE, 0xFF79B8FF);
            context.fill(hx, hy, hx + HANDLE_SIZE, hy + 1, white);
            context.fill(hx, hy + HANDLE_SIZE - 1, hx + HANDLE_SIZE, hy + HANDLE_SIZE, white);
        }
    }

    private boolean isInEditButton(double mouseX, double mouseY) {
        return mouseX >= EDIT_BTN_X && mouseX <= EDIT_BTN_X + EDIT_BTN_SIZE
            && mouseY >= EDIT_BTN_Y && mouseY <= EDIT_BTN_Y + EDIT_BTN_SIZE;
    }

    private boolean isInBanner(double mouseX, double mouseY) {
        int x = bannerX;
        int y = currentBannerY();
        return mouseX >= x && mouseX <= x + bannerW && mouseY >= y && mouseY <= y + bannerH();
    }

    private boolean isOnResizeHandle(double mouseX, double mouseY) {
        int x = bannerX + bannerW;
        int y = currentBannerY() + bannerH();
        return mouseX >= x - HANDLE_SIZE && mouseX <= x + HANDLE_SIZE
            && mouseY >= y - HANDLE_SIZE && mouseY <= y + HANDLE_SIZE;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isInEditButton(mouseX, mouseY)) {
            if (editMode) {
                saveBannerSettings();
            }
            editMode = !editMode;
            return true;
        }

        if (button == 0 && editMode) {
            if (isOnResizeHandle(mouseX, mouseY)) {
                resizingBanner = true;
                return true;
            }
            if (isInBanner(mouseX, mouseY)) {
                draggingBanner = true;
                dragOffsetX = (int) mouseX - bannerX;
                dragOffsetY = (int) mouseY - currentBannerY();
                return true;
            }
        }

        if (button == 0 && !editMode && isInBanner(mouseX, mouseY)) {
            openCurrentBannerLink();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (button == 0 && resizingBanner) {
            bannerW = Math.max(BANNER_MIN_W, Math.min(BANNER_MAX_W, (int) (mouseX - bannerX)));
            clampBanner();
            return true;
        }
        if (button == 0 && draggingBanner) {
            bannerX = (int) mouseX - dragOffsetX;
            bannerY = (int) mouseY - dragOffsetY;
            clampBanner();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && (draggingBanner || resizingBanner)) {
            draggingBanner = false;
            resizingBanner = false;
            saveBannerSettings();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void clampBanner() {
        bannerX = Math.max(0, Math.min(width - bannerW, bannerX));
        int y = currentBannerY();
        bannerY = Math.max(0, Math.min(height - bannerH(), y));
    }

    private void openCurrentBannerLink() {
        long cycle = System.currentTimeMillis() / 5000L;
        String url = (cycle & 1L) == 1L ? DISCORD_URL : YOUTUBE_URL;
        try {
            Util.getOperatingSystem().open(URI.create(url));
        } catch (Exception ignored) {
            // The device has no browser to open; nothing else to do.
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
                     }
                     
