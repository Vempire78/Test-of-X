package dev.xclient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import dev.xclient.hitbox.HitBoxSettings;
import dev.xclient.hitbox.HitBoxWeaponFilter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/**
 * HitBox settings: tabs on top, a scrollable list of options below.
 * Every option of the module is here. Touch friendly: big rows, a wide scrollbar,
 * and Up / Down buttons next to the list.
 * Based on Combat Hitboxes+ by TrueWulf (Apache-2.0).
 */
public final class HitBoxSettingsScreen extends Screen {
    private static final String[] TABS = {
        "General", "Show", "Colours", "Lines", "Shield", "Pearls", "Filter", "Speed"
    };
    private static final int ROW_H = 22;

    /** Remembered between openings. */
    private static int currentTab = 0;

    private final XClientConfig config;
    private final Screen parent;

    private final List<ClickableWidget> rows = new ArrayList<>();
    private int scroll;
    private int contentHeight;
    private int listLeft;
    private int listWidth;
    private int listTop;
    private int listBottom;
    private int barX;

    private ClickableWidget dragging;
    private boolean draggingBar;
    private int barGrab;

    public HitBoxSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - HitBox"));
        this.config = config;
        this.parent = parent;
    }

    // ------------------------------------------------------------------ layout

    @Override
    protected void init() {
        rows.clear();
        int panelW = Math.min(330, width - 12);
        int panelX = width / 2 - panelW / 2;

        // Tabs, two rows of four.
        int tabW = (panelW - 3 * 3) / 4;
        for (int i = 0; i < TABS.length; i++) {
            final int index = i;
            ButtonWidget tab = ButtonWidget.builder(
                Text.literal((i == currentTab ? "> " : "") + TABS[i]),
                b -> {
                    currentTab = index;
                    scroll = 0;
                    clearAndInit();
                }
            ).dimensions(panelX + (i % 4) * (tabW + 3), 20 + (i / 4) * 20, tabW, 18).build();
            addDrawableChild(tab);
        }

        listTop = 64;
        listBottom = height - 28;
        listLeft = panelX;
        listWidth = panelW - 14;
        barX = panelX + panelW - 10;

        int backWidth = 62;
        int keybindWidth = 82;
        int resetX = panelX + backWidth + keybindWidth + 12;
        int resetWidth = panelW - backWidth - keybindWidth - 12;
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> client.setScreen(parent))
            .dimensions(panelX, height - 24, backWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Keybind"), b ->
            client.setScreen(new ModuleKeybindSettingsScreen(config, this, "HitBox")))
            .dimensions(panelX + backWidth + 3, height - 24, keybindWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset all HitBox options"), b -> {
            HitBoxSettings.resetDefaults();
            clearAndInit();
        }).dimensions(resetX, height - 24, resetWidth, 20).build());

        // Up / Down buttons for touch screens.
        addDrawableChild(ButtonWidget.builder(Text.literal("^"), b -> scrollBy(-ROW_H * 3))
            .dimensions(barX - 1, listTop, 12, 14).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("v"), b -> scrollBy(ROW_H * 3))
            .dimensions(barX - 1, listBottom - 14, 12, 14).build());

        buildTab(currentTab);
        contentHeight = rows.size() * ROW_H;
        clampScroll();
        layoutRows();
    }

    private void buildTab(int tab) {
        switch (tab) {
            case 0 -> {
                toggle("Highlight targeted entity", () -> HitBoxSettings.highlightTarget, v -> HitBoxSettings.highlightTarget = v);
                toggle("Eye height line", () -> HitBoxSettings.renderEyeHeight, v -> HitBoxSettings.renderEyeHeight = v);
                toggle("Look direction", () -> HitBoxSettings.renderLookDir, v -> HitBoxSettings.renderLookDir = v);
                toggle("Look direction as plain line", () -> HitBoxSettings.lineLookDir, v -> HitBoxSettings.lineLookDir = v);
                slider("Look direction length", 0.5, 6.0, 0.5, () -> HitBoxSettings.lookLength, v -> HitBoxSettings.lookLength = (float) v);
                toggle("Hide stuck arrows / stingers", () -> HitBoxSettings.hideStuckArrows, v -> HitBoxSettings.hideStuckArrows = v);
                toggle("Hide firework hitboxes", () -> HitBoxSettings.hideFireworks, v -> HitBoxSettings.hideFireworks = v);
                toggle("Dragon part boxes", () -> HitBoxSettings.showDragonParts, v -> HitBoxSettings.showDragonParts = v);
                toggle("Vehicle seat marker", () -> HitBoxSettings.showVehicleSeat, v -> HitBoxSettings.showVehicleSeat = v);
            }
            case 1 -> {
                toggle("Players", () -> HitBoxSettings.showPlayers, v -> HitBoxSettings.showPlayers = v);
                toggle("Mobs and animals", () -> HitBoxSettings.showMobs, v -> HitBoxSettings.showMobs = v);
                toggle("Projectiles", () -> HitBoxSettings.showProjectiles, v -> HitBoxSettings.showProjectiles = v);
                toggle("Other (items, XP, boats...)", () -> HitBoxSettings.showOthers, v -> HitBoxSettings.showOthers = v);
                toggle("My own box in third person", () -> HitBoxSettings.showSelfThirdPerson, v -> HitBoxSettings.showSelfThirdPerson = v);
            }
            case 2 -> {
                color("Normal box", () -> HitBoxSettings.hitBoxColor, v -> HitBoxSettings.hitBoxColor = v);
                color("Targeted box", () -> HitBoxSettings.targetBoxColor, v -> HitBoxSettings.targetBoxColor = v);
                color("Eye height line", () -> HitBoxSettings.eyeColor, v -> HitBoxSettings.eyeColor = v);
                color("Look direction", () -> HitBoxSettings.lookColor, v -> HitBoxSettings.lookColor = v);
                color("Outline", () -> HitBoxSettings.outlineColor, v -> HitBoxSettings.outlineColor = v);
                color("Blocking shield", () -> HitBoxSettings.shieldColor, v -> HitBoxSettings.shieldColor = v);
                color("Pearl: mine", () -> HitBoxSettings.pearlOwnColor, v -> HitBoxSettings.pearlOwnColor = v);
                color("Pearl: enemy", () -> HitBoxSettings.pearlEnemyColor, v -> HitBoxSettings.pearlEnemyColor = v);
                color("Pearl: unknown owner", () -> HitBoxSettings.pearlUnknownColor, v -> HitBoxSettings.pearlUnknownColor = v);
            }
            case 3 -> {
                slider("Line width (near)", 0.5, 8.0, 0.5, () -> HitBoxSettings.line1, v -> HitBoxSettings.line1 = (float) v);
                slider("Far distance (blocks)", 2, 128, 1, () -> HitBoxSettings.distFor2, v -> HitBoxSettings.distFor2 = v);
                slider("Line width (far)", 0.5, 8.0, 0.5, () -> HitBoxSettings.line2, v -> HitBoxSettings.line2 = (float) v);
                toggle("Outline behind box", () -> HitBoxSettings.outlineEnabled, v -> HitBoxSettings.outlineEnabled = v);
                slider("Outline thickness x", 1.0, 4.0, 0.5, () -> HitBoxSettings.outlineMultiplier, v -> HitBoxSettings.outlineMultiplier = (float) v);
            }
            case 4 -> {
                toggle("Colour box when blocking", () -> HitBoxSettings.shieldColorEnabled, v -> HitBoxSettings.shieldColorEnabled = v);
                toggle("Only when I target them", () -> HitBoxSettings.shieldOnlyTarget, v -> HitBoxSettings.shieldOnlyTarget = v);
                color("Blocking shield colour", () -> HitBoxSettings.shieldColor, v -> HitBoxSettings.shieldColor = v);
            }
            case 5 -> {
                toggle("Ender pearl boxes", () -> HitBoxSettings.pearlsEnabled, v -> HitBoxSettings.pearlsEnabled = v);
                toggle("My pearls", () -> HitBoxSettings.pearlOwn, v -> HitBoxSettings.pearlOwn = v);
                toggle("Other players' pearls", () -> HitBoxSettings.pearlOthers, v -> HitBoxSettings.pearlOthers = v);
                toggle("Pearls with unknown owner", () -> HitBoxSettings.pearlUnknown, v -> HitBoxSettings.pearlUnknown = v);
                slider("Pearl line width", 0.5, 8.0, 0.5, () -> HitBoxSettings.pearlLineWidth, v -> HitBoxSettings.pearlLineWidth = (float) v);
                color("Pearl: mine", () -> HitBoxSettings.pearlOwnColor, v -> HitBoxSettings.pearlOwnColor = v);
                color("Pearl: enemy", () -> HitBoxSettings.pearlEnemyColor, v -> HitBoxSettings.pearlEnemyColor = v);
                color("Pearl: unknown owner", () -> HitBoxSettings.pearlUnknownColor, v -> HitBoxSettings.pearlUnknownColor = v);
            }
            case 6 -> {
                toggle("Only show while holding a weapon", () -> HitBoxSettings.weaponFilterEnabled, v -> HitBoxSettings.weaponFilterEnabled = v);
                toggle("Also check off-hand", () -> HitBoxSettings.filterOffHand, v -> HitBoxSettings.filterOffHand = v);
                for (int i = 0; i < HitBoxWeaponFilter.RULES.length; i++) {
                    final int index = i;
                    toggle(HitBoxWeaponFilter.RULES[i].label(), () -> HitBoxSettings.weaponOn[index], v -> HitBoxSettings.weaponOn[index] = v);
                }
            }
            default -> {
                slider("Render distance (blocks)", 4, 128, 2, () -> HitBoxSettings.renderDistance, v -> HitBoxSettings.renderDistance = v);
                slider("Max boxes per frame", 1, 200, 1, () -> HitBoxSettings.maxBoxes, v -> HitBoxSettings.maxBoxes = (int) Math.round(v));
                toggle("Skip entities off-screen", () -> HitBoxSettings.frustumCulling, v -> HitBoxSettings.frustumCulling = v);
            }
        }
    }

    // ------------------------------------------------------------------ row builders

    private void toggle(String label, BooleanSupplier get, java.util.function.Consumer<Boolean> set) {
        rows.add(ButtonWidget.builder(toggleText(label, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(toggleText(label, get.getAsBoolean()));
        }).dimensions(listLeft, 0, listWidth, 20).build());
    }

    private static Text toggleText(String label, boolean on) {
        return Text.literal(label + ": " + (on ? "ON" : "OFF"));
    }

    private void slider(String label, double min, double max, double step,
            DoubleSupplier get, DoubleConsumer set) {
        rows.add(new ValueSlider(listLeft, listWidth, label, min, max, step, get.getAsDouble(), set));
    }

    private void color(String label, IntSupplier get, IntConsumer set) {
        rows.add(ButtonWidget.builder(Text.literal(label + ":  ").append(
            Text.literal("\u2588\u2588\u2588").styled(s -> s.withColor(get.getAsInt() & 0xFFFFFF))
        ), b -> client.setScreen(new HitBoxColorScreen(config, this, label, get, set)))
            .dimensions(listLeft, 0, listWidth, 20).build());
    }

    // ------------------------------------------------------------------ scrolling

    private int viewHeight() {
        return listBottom - listTop;
    }

    private int maxScroll() {
        return Math.max(0, contentHeight - viewHeight());
    }

    private void clampScroll() {
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
    }

    private void scrollBy(int amount) {
        scroll += amount;
        clampScroll();
        layoutRows();
    }

    private void layoutRows() {
        int y = listTop - scroll;
        for (ClickableWidget row : rows) {
            row.setX(listLeft);
            row.setY(y);
            y += ROW_H;
        }
    }

    private boolean inList(double mx, double my) {
        return my >= listTop && my < listBottom && mx >= listLeft && mx < listLeft + listWidth;
    }

    private int thumbHeight() {
        return Math.max(24, viewHeight() * viewHeight() / Math.max(1, contentHeight));
    }

    private int thumbY() {
        int travel = viewHeight() - thumbHeight();
        int max = maxScroll();
        return max == 0 ? listTop : listTop + travel * scroll / max;
    }

    private void scrollFromThumb(double mouseY) {
        int travel = Math.max(1, viewHeight() - thumbHeight());
        double top = Math.max(listTop, Math.min(listBottom - thumbHeight(), mouseY - barGrab));
        scroll = (int) Math.round((top - listTop) / travel * maxScroll());
        clampScroll();
        layoutRows();
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (maxScroll() > 0 && mouseX >= barX - 2 && mouseX <= barX + 12
                && mouseY >= listTop + 14 && mouseY <= listBottom - 14) {
            draggingBar = true;
            int ty = thumbY();
            if (mouseY >= ty && mouseY <= ty + thumbHeight()) {
                barGrab = (int) mouseY - ty;
            } else {
                barGrab = thumbHeight() / 2;
                scrollFromThumb(mouseY);
            }
            return true;
        }
        if (inList(mouseX, mouseY)) {
            for (ClickableWidget row : rows) {
                if (row.getY() + 20 <= listTop || row.getY() >= listBottom) {
                    continue;
                }
                if (row.mouseClicked(mouseX, mouseY, button)) {
                    dragging = row;
                    return true;
                }
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (draggingBar) {
            scrollFromThumb(mouseY);
            return true;
        }
        if (dragging != null) {
            return dragging.mouseDragged(mouseX, mouseY, button, dx, dy);
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingBar = false;
        if (dragging != null) {
            ClickableWidget w = dragging;
            dragging = null;
            w.mouseReleased(mouseX, mouseY, button);
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (vertical != 0) {
            scrollBy(vertical > 0 ? -ROW_H : ROW_H);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer,
            "HITBOX  -  " + TABS[currentTab], width / 2, 6, 0xFF8CC8FF);

        super.render(context, mouseX, mouseY, delta);

        // Option list, clipped so rows never draw over the tabs or buttons.
        context.fill(listLeft - 3, listTop - 2, listLeft + listWidth + 3, listBottom + 2, 0x70101520);
        context.enableScissor(listLeft - 3, listTop, listLeft + listWidth + 3, listBottom);
        for (ClickableWidget row : rows) {
            if (row.getY() + 20 > listTop && row.getY() < listBottom) {
                row.render(context, mouseX, mouseY, delta);
            }
        }
        context.disableScissor();

        if (maxScroll() > 0) {
            context.fill(barX + 2, listTop + 16, barX + 8, listBottom - 16, 0xFF3A4556);
            int th = thumbHeight();
            int travelTop = listTop + 16;
            int travel = (listBottom - 16 - travelTop) - th;
            int ty = travelTop + (maxScroll() == 0 ? 0 : travel * scroll / maxScroll());
            context.fill(barX, ty, barX + 10, ty + th, draggingBar ? 0xFFB7DDFF : 0xFF8CC8FF);
        }
    }

    @Override
    public void removed() {
        config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    // ------------------------------------------------------------------ slider

    private static final class ValueSlider extends SliderWidget {
        private final String label;
        private final double min;
        private final double max;
        private final double step;
        private final DoubleConsumer onChange;

        ValueSlider(int x, int w, String label, double min, double max, double step,
                double current, DoubleConsumer onChange) {
            super(x, 0, w, 20, Text.empty(), (current - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.step = step;
            this.onChange = onChange;
            updateMessage();
        }

        private double current() {
            double raw = min + value * (max - min);
            double snapped = Math.round(raw / step) * step;
            return Math.max(min, Math.min(max, snapped));
        }

        @Override
        protected void updateMessage() {
            double v = current();
            String text = v == Math.rint(v)
                ? Integer.toString((int) v)
                : String.format(Locale.ROOT, "%.1f", v);
            setMessage(Text.literal(label + ": " + text));
        }

        @Override
        protected void applyValue() {
            onChange.accept(current());
        }
    }
        }
