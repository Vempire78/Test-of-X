package dev.xclient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dev.xclient.armorhud.ArmorHudSettingsScreen;
import dev.xclient.coordinates.CoordinatesSettingsScreen;
import dev.xclient.freelook.FreeLookSettingsScreen;
import dev.xclient.healthindicators.HealthIndicatorsSettingsScreen;
import dev.xclient.nofriendlyfire.NoFriendlyFireSettingsScreen;
import dev.xclient.keystrokes.KeystrokesSettingsScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * XGui is the main XClient control centre.
 * The module list is rendered manually so search never loses focus and the
 * mouse wheel can scroll the list independently of the rest of the screen.
 */
public final class XClientScreen extends Screen {
    private final ModuleManager modules;
    private final XClientConfig config;

    private String category = "All";
    private TextFieldWidget search;
    private int scroll;
    private final List<ClientModule> visibleModules = new ArrayList<>();

    private int panelLeft;
    private int panelTop;
    private int listTop;
    private int listBottom;

    // Scrollbar dragging state. Both left and right mouse buttons are supported.
    private boolean draggingScrollbar;
    private int scrollbarDragOffset;

    public XClientScreen(ModuleManager modules, XClientConfig config) {
        super(Text.literal("XGui"));
        this.modules = modules;
        this.config = config;
    }

    @Override
    protected void init() {
        panelLeft = Math.max(8, width / 2 - 170);
        panelTop = Math.max(8, height / 2 - 125);
        listTop = panelTop + 111;
        listBottom = panelTop + 300;

        search = new TextFieldWidget(
            textRenderer, panelLeft + 14, panelTop + 43, 312, 20,
            Text.literal("Search modules")
        );
        search.setPlaceholder(Text.literal("Search modules..."));
        addDrawableChild(search);

        String[] categories = {"All", "HUD", "PvP", "Visuals", "SMP"};
        int[] tabWidths = {36, 42, 42, 56, 42};
        int tabX = panelLeft + 14;
        for (int i = 0; i < categories.length; i++) {
            String tab = categories[i];
            int tabWidth = tabWidths[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(tab), button -> {
                category = tab;
                scroll = 0;
                clearAndInit();
            }).dimensions(tabX, panelTop + 72, tabWidth, 19).build());
            tabX += tabWidth + 4;
        }


        addDrawableChild(ButtonWidget.builder(
            Text.literal("Settings / Presets"),
            button -> client.setScreen(new ClientHubScreen(modules, config, this))
        ).dimensions(panelLeft + 14, panelTop + 309, 145, 19).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Done"),
            button -> close()
        ).dimensions(panelLeft + 276, panelTop + 309, 50, 19).build());

        updateVisibleModules();
    }

    private void updateVisibleModules() {
        visibleModules.clear();
        String query = search == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);


        for (ClientModule module : modules.all()) {
            if (!category.equals("All") && !module.category().equals(category)) {
                continue;
            }
            if (!query.isEmpty()
                    && !module.name().toLowerCase(Locale.ROOT).contains(query)
                    && !module.description().toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            visibleModules.add(module);
        }

        int rowsVisible = Math.max(1, (listBottom - listTop) / 25);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, visibleModules.size() - rowsVisible)));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        panelLeft = Math.max(8, width / 2 - 170);
        panelTop = Math.max(8, height / 2 - 125);
        listTop = panelTop + 111;
        listBottom = panelTop + 300;

        // XGui panel and header
        context.fill(panelLeft, panelTop, panelLeft + 340, panelTop + 335, 0xF0141924);
        context.fill(panelLeft, panelTop, panelLeft + 340, panelTop + 32, 0xFF202B3B);
        context.fill(panelLeft, panelTop + 31, panelLeft + 340, panelTop + 33, 0xFF79B8FF);
        context.drawText(textRenderer, "XGUI", panelLeft + 14, panelTop + 11, 0xFFFFFFFF, true);
        context.drawText(textRenderer, "CLIENT CONTROL CENTRE",
            panelLeft + 72, panelTop + 12, 0xFF9EADC2, false);

        // Search changes are read every frame; no re-init means typing retains focus.
        updateVisibleModules();
        super.render(context, mouseX, mouseY, delta);

        context.drawText(textRenderer,
            category + "  •  " + visibleModules.size() + " modules",
            panelLeft + 14, panelTop + 98, 0xFF9EADC2, false);


        int rowsVisible = Math.max(1, (listBottom - listTop) / 25);
        int end = Math.min(visibleModules.size(), scroll + rowsVisible);
        int y = listTop;

        for (int i = scroll; i < end; i++) {
            ClientModule module = visibleModules.get(i);
            boolean hovered = mouseX >= panelLeft + 12 && mouseX <= panelLeft + 328
                && mouseY >= y && mouseY < y + 22;

            context.fill(panelLeft + 12, y, panelLeft + 328, y + 22,
                hovered ? 0xFF303C50 : 0xFF242D3B);
            context.fill(panelLeft + 12, y, panelLeft + 15, y + 22,
                module.enabled() ? 0xFF62D69B : 0xFF596579);

            context.drawText(textRenderer, module.name(),
                panelLeft + 22, y + 4, 0xFFFFFFFF, true);

            String state = module.enabled() ? "ON" : "OFF";
            int stateColor = module.enabled() ? 0xFF75E0A8 : 0xFF9AA6B8;
            context.drawText(textRenderer, state,
                panelLeft + 274, y + 4, stateColor, true);

            if (module.name().equals("Zoom") || module.name().equals("Brightness")
                    || module.name().equals("Totem Tweaks") || module.name().equals("Shield Fixes")
                    || module.name().equals("Shield Status") || module.name().equals("Motion Blur")
                    || module.name().equals("Crosshair Indicator") || module.name().equals("Rescale")
                    || module.name().equals("HitBox") || module.name().equals("Armor HUD")
                    || module.name().equals("Keystrokes") || module.name().equals("Auto Sprint Fix")
                    || module.name().equals("Coordinates") || module.name().equals("Free Look")
                    || module.name().equals("Health Indicators")
                    || module.name().equals("No Friendly Fire")) {
                context.drawText(textRenderer, "⚙",
                    panelLeft + 310, y + 4, 0xFF8CC8FF, true);
            }
            y += 25;
        }

        if (visibleModules.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer,
                "No modules found", panelLeft + 170, listTop + 20, 0xFF9EADC2);
        }

        // Scrollbar: wider hit target than the visible track for touch/mobile use.
        if (visibleModules.size() > rowsVisible) {
            int trackX = panelLeft + 330;
            int trackHeight = listBottom - listTop;
            context.fill(trackX + 3, listTop, trackX + 7, listBottom, 0xFF3A4556);
            int thumbHeight = Math.max(22,
                trackHeight * rowsVisible / visibleModules.size());
            int maxScroll = visibleModules.size() - rowsVisible;
            int thumbY = listTop + (trackHeight - thumbHeight) * scroll / maxScroll;
            context.fill(trackX + 2, thumbY, trackX + 8, thumbY + thumbHeight,
                draggingScrollbar ? 0xFFB7DDFF : 0xFF8CC8FF);
        }

        context.drawText(textRenderer, "Scroll to browse  •  Search by name or description",
            panelLeft + 14, panelTop + 317, 0xFF8997AA, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        updateVisibleModules();

        // Grab the scrollbar with either left-click or right-click.
        // Clicking the track pages toward that position; dragging then follows the pointer.
        if ((button == 0 || button == 1)
                && visibleModules.size() > Math.max(1, (listBottom - listTop) / 25)
                && mouseX >= panelLeft + 324 && mouseX <= panelLeft + 340
                && mouseY >= listTop && mouseY <= listBottom) {
            draggingScrollbar = true;
            int rowsVisible = Math.max(1, (listBottom - listTop) / 25);
            int trackHeight = listBottom - listTop;
            int thumbHeight = Math.max(22, trackHeight * rowsVisible / visibleModules.size());
            int thumbTravel = Math.max(1, trackHeight - thumbHeight);
            int maxScroll = Math.max(1, visibleModules.size() - rowsVisible);
            int thumbY = listTop + thumbTravel * scroll / maxScroll;

            if (mouseY >= thumbY && mouseY <= thumbY + thumbHeight) {
                scrollbarDragOffset = (int) mouseY - thumbY;
            } else {
                scrollbarDragOffset = thumbHeight / 2;
                updateScrollFromMouse(mouseY);
            }
            return true;
        }

        if (button != 0) {
            return false;
        }

        int rowsVisible = Math.max(1, (listBottom - listTop) / 25);
        int end = Math.min(visibleModules.size(), scroll + rowsVisible);

        if (mouseX >= panelLeft + 12 && mouseX <= panelLeft + 328
                && mouseY >= listTop && mouseY < listBottom) {
            int row = (int) ((mouseY - listTop) / 25);
            int index = scroll + row;
            if (index >= 0 && index < end) {
                ClientModule module = visibleModules.get(index);
                if ((module.name().equals("Zoom") || module.name().equals("Brightness")
                        || module.name().equals("Totem Tweaks") || module.name().equals("Shield Fixes")
                        || module.name().equals("Shield Status") || module.name().equals("Motion Blur")
                        || module.name().equals("Crosshair Indicator") || module.name().equals("Rescale")
                        || module.name().equals("HitBox") || module.name().equals("Armor HUD")
                        || module.name().equals("Keystrokes") || module.name().equals("Auto Sprint Fix")
                        || module.name().equals("Coordinates") || module.name().equals("Free Look")
                        || module.name().equals("Health Indicators")
                        || module.name().equals("No Friendly Fire"))
                        && mouseX >= panelLeft + 302) {
                    if (module.name().equals("Zoom")) {
                        client.setScreen(new ZoomSettingsScreen(config, this));
                    } else if (module.name().equals("Brightness")) {
                        client.setScreen(new BrightnessSettingsScreen(config, this));
                    } else if (module.name().equals("Totem Tweaks")) {
                        client.setScreen(new TotemTweaksSettingsScreen(config, this));
                    } else if (module.name().equals("Shield Fixes")) {
                        client.setScreen(new ShieldFixesSettingsScreen(config, this));
                    } else if (module.name().equals("Shield Status")) {
                        client.setScreen(new ShieldStatusSettingsScreen(config, this));
                    } else if (module.name().equals("Motion Blur")) {
                        client.setScreen(new MotionBlurSettingsScreen(config, this));
                    } else if (module.name().equals("Crosshair Indicator")) {
                        client.setScreen(new CrosshairIndicatorSettingsScreen(config, this));
                    } else if (module.name().equals("Rescale")) {
                        client.setScreen(new RescaleSettingsScreen(config, this));
                    } else if (module.name().equals("HitBox")) {
                        client.setScreen(new HitBoxSettingsScreen(config, this));
                    } else if (module.name().equals("Armor HUD")) {
                        client.setScreen(new ArmorHudSettingsScreen(config, this));
                    } else if (module.name().equals("Keystrokes")) {
                        client.setScreen(new KeystrokesSettingsScreen(config, this));
                    } else if (module.name().equals("Free Look")) {
                        client.setScreen(new FreeLookSettingsScreen(config, this));
                    } else if (module.name().equals("No Friendly Fire")) {
                        client.setScreen(new NoFriendlyFireSettingsScreen(config, this));
                    } else if (module.name().equals("Health Indicators")) {
                        client.setScreen(new HealthIndicatorsSettingsScreen(config, this));
                    } else if (module.name().equals("Coordinates")) {
                        client.setScreen(new CoordinatesSettingsScreen(config, this));
                    } else if (module.name().equals("Auto Sprint Fix")) {
                        client.setScreen(new ModuleKeybindSettingsScreen(config, this, "Auto Sprint Fix"));
                    }
                } else {
                    module.toggle();
                    modules.save(config);
                }
                return true;
            }
        }
        return false;
    }

    private void updateScrollFromMouse(double mouseY) {
        updateVisibleModules();
        int rowsVisible = Math.max(1, (listBottom - listTop) / 25);
        int maxScroll = Math.max(0, visibleModules.size() - rowsVisible);
        if (maxScroll == 0) {
            scroll = 0;
            return;
        }

        int trackHeight = listBottom - listTop;
        int thumbHeight = Math.max(22, trackHeight * rowsVisible / visibleModules.size());
        int thumbTravel = Math.max(1, trackHeight - thumbHeight);
        int thumbTop = (int) mouseY - scrollbarDragOffset;
        int clampedTop = Math.max(listTop, Math.min(listBottom - thumbHeight, thumbTop));
        scroll = Math.round((clampedTop - listTop) * maxScroll / (float) thumbTravel);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button,
                                double deltaX, double deltaY) {
        if (draggingScrollbar && (button == 0 || button == 1)) {
            updateScrollFromMouse(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingScrollbar && (button == 0 || button == 1)) {
            draggingScrollbar = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                 double horizontalAmount, double verticalAmount) {
        if (mouseX < panelLeft || mouseX > panelLeft + 340
                || mouseY < listTop - 4 || mouseY > listBottom + 4) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        updateVisibleModules();
        int rowsVisible = Math.max(1, (listBottom - listTop) / 25);
        int maxScroll = Math.max(0, visibleModules.size() - rowsVisible);

        if (verticalAmount < 0) {
            scroll = Math.min(maxScroll, scroll + 1);
        } else if (verticalAmount > 0) {
            scroll = Math.max(0, scroll - 1);
        }
        return true;
    }

    @Override
    public void close() {
        modules.save(config);
        config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
                        }
