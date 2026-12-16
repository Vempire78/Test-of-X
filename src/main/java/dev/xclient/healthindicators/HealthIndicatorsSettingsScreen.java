package dev.xclient.healthindicators;

import dev.xclient.ModuleKeybindSettingsScreen;
import dev.xclient.XClient;
import dev.xclient.XClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Health Indicators settings. Five small pages, tap a button to change its value.
 * The keybind button (page 1) opens the shared module keybind screen (can be set to None).
 */
public final class HealthIndicatorsSettingsScreen extends Screen {

    private static final String[] PAGE_NAMES = {"Display", "Style", "Who", "When", "Damage direction"};
    private static final String[] COLOR_NAMES = {
        "Red", "Green", "Yellow", "Blue", "Cyan", "Orange", "Purple", "Pink", "White"
    };
    private static final int[] COLOR_VALUES = {
        0xFF0000, 0x00FF00, 0xFFFF00, 0x3C78FF, 0x00FFFF, 0xFF8800, 0xB44CFF, 0xFF69B4, 0xFFFFFF
    };

    private final XClientConfig config;
    private final Screen parent;
    private int page;
    private int slot;

    public HealthIndicatorsSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Health Indicators"));
        this.config = config;
        this.parent = parent;
    }

    private int left() { return width / 2 - 153; }
    private int right() { return width / 2 + 3; }
    private int top() { return Math.max(34, height / 2 - 64); }

    @Override
    protected void init() {
        slot = 0;
        switch (page) {
            case 0 -> {
                option("Type: " + HealthIndicatorsSettings.type.label,
                    () -> HealthIndicatorsSettings.type = HealthIndicatorsSettings.type.next());
                option("Indicators: " + onOff(HealthIndicatorsSettings.showIndicators),
                    () -> HealthIndicatorsSettings.showIndicators = !HealthIndicatorsSettings.showIndicators);
                option("Armor points: " + onOff(HealthIndicatorsSettings.showArmor),
                    () -> HealthIndicatorsSettings.showArmor = !HealthIndicatorsSettings.showArmor);
                option("Size: " + trim(HealthIndicatorsSettings.size),
                    () -> HealthIndicatorsSettings.size = (float) next(HealthIndicatorsSettings.size,
                        new double[] {0.010, 0.015, 0.020, 0.025, 0.030, 0.040, 0.050, 0.075, 0.100}));
                option("Opacity: " + HealthIndicatorsSettings.opacity + "%",
                    () -> HealthIndicatorsSettings.opacity = next(HealthIndicatorsSettings.opacity,
                        new int[] {100, 90, 75, 50, 25}));
                option("Height offset: " + trim(HealthIndicatorsSettings.offset),
                    () -> HealthIndicatorsSettings.offset = next(HealthIndicatorsSettings.offset,
                        new double[] {0, 0.5, 1, 2, 3, 5, -0.5, -1, -2}));
                option("Icons per row: " + HealthIndicatorsSettings.iconsPerRow,
                    () -> HealthIndicatorsSettings.iconsPerRow = next(HealthIndicatorsSettings.iconsPerRow,
                        new int[] {5, 8, 10, 15, 20}));
                addDrawableChild(ButtonWidget.builder(
                    Text.literal("Keybind: " + XClient.getModuleKeyName("Health Indicators")),
                    button -> client.setScreen(new ModuleKeybindSettingsScreen(config, this, "Health Indicators"))
                ).dimensions(right(), top() + 72, 150, 20).build());
            }
            case 1 -> {
                option("Heart effects: " + onOff(HealthIndicatorsSettings.heartEffects),
                    () -> HealthIndicatorsSettings.heartEffects = !HealthIndicatorsSettings.heartEffects);
                option("Number colour: " + colorName(HealthIndicatorsSettings.numberColor),
                    () -> HealthIndicatorsSettings.numberColor = nextColor(HealthIndicatorsSettings.numberColor));
                option("Number shadow: " + onOff(HealthIndicatorsSettings.numberShadow),
                    () -> HealthIndicatorsSettings.numberShadow = !HealthIndicatorsSettings.numberShadow);
                option("Decimals: " + HealthIndicatorsSettings.decimals,
                    () -> HealthIndicatorsSettings.decimals = next(HealthIndicatorsSettings.decimals,
                        new int[] {0, 1, 2, 3}));
                option("Dynamic limit: " + HealthIndicatorsSettings.dynamicThreshold,
                    () -> HealthIndicatorsSettings.dynamicThreshold = next(HealthIndicatorsSettings.dynamicThreshold,
                        new int[] {20, 50, 100, 200}));
                option("Percent mode: " + onOff(HealthIndicatorsSettings.percentage),
                    () -> HealthIndicatorsSettings.percentage = !HealthIndicatorsSettings.percentage);
                option("Percent max: " + HealthIndicatorsSettings.percentMax,
                    () -> HealthIndicatorsSettings.percentMax = next(HealthIndicatorsSettings.percentMax,
                        new int[] {10, 20, 40, 100}));
                option("Higher for players: " + onOff(HealthIndicatorsSettings.higherOffsetForPlayers),
                    () -> HealthIndicatorsSettings.higherOffsetForPlayers = !HealthIndicatorsSettings.higherOffsetForPlayers);
            }
            case 2 -> {
                option("Passive mobs: " + onOff(HealthIndicatorsSettings.passiveMobs),
                    () -> HealthIndicatorsSettings.passiveMobs = !HealthIndicatorsSettings.passiveMobs);
                option("Hostile mobs: " + onOff(HealthIndicatorsSettings.hostileMobs),
                    () -> HealthIndicatorsSettings.hostileMobs = !HealthIndicatorsSettings.hostileMobs);
                option("Players: " + onOff(HealthIndicatorsSettings.players),
                    () -> HealthIndicatorsSettings.players = !HealthIndicatorsSettings.players);
                option("Myself: " + onOff(HealthIndicatorsSettings.self),
                    () -> HealthIndicatorsSettings.self = !HealthIndicatorsSettings.self);
                option("Through walls: " + onOff(HealthIndicatorsSettings.showThroughWalls),
                    () -> HealthIndicatorsSettings.showThroughWalls = !HealthIndicatorsSettings.showThroughWalls);
                option("List mode: " + (HealthIndicatorsSettings.blacklist ? "Blacklist" : "Whitelist"),
                    () -> HealthIndicatorsSettings.blacklist = !HealthIndicatorsSettings.blacklist);
                option("Always show players: " + onOff(HealthIndicatorsSettings.overridePlayers),
                    () -> HealthIndicatorsSettings.overridePlayers = !HealthIndicatorsSettings.overridePlayers);
                addDrawableChild(ButtonWidget.builder(
                    Text.literal("Edit entity list"),
                    button -> client.setScreen(new HealthIndicatorsListScreen(config, this))
                ).dimensions(right(), top() + 72, 150, 20).build());
            }
            case 3 -> {
                option("After attack: " + onOff(HealthIndicatorsSettings.afterAttack),
                    () -> HealthIndicatorsSettings.afterAttack = !HealthIndicatorsSettings.afterAttack);
                option("Show for: " + HealthIndicatorsSettings.timeAfterHit + " s",
                    () -> HealthIndicatorsSettings.timeAfterHit = next(HealthIndicatorsSettings.timeAfterHit,
                        new int[] {5, 10, 30, 60, 120}));
                option("Damaged only: " + onOff(HealthIndicatorsSettings.damagedOnly),
                    () -> HealthIndicatorsSettings.damagedOnly = !HealthIndicatorsSettings.damagedOnly);
                option("Max health: " + HealthIndicatorsSettings.maxHealthPercentage + "%",
                    () -> HealthIndicatorsSettings.maxHealthPercentage = next(HealthIndicatorsSettings.maxHealthPercentage,
                        new int[] {25, 50, 75, 100}));
                option("Looking at: " + onOff(HealthIndicatorsSettings.lookingAt),
                    () -> HealthIndicatorsSettings.lookingAt = !HealthIndicatorsSettings.lookingAt);
                option("Reach: " + HealthIndicatorsSettings.reach,
                    () -> HealthIndicatorsSettings.reach = next(HealthIndicatorsSettings.reach,
                        new int[] {3, 5, 10, 20, 50}));
                option("Within distance: " + onOff(HealthIndicatorsSettings.withinDistance),
                    () -> HealthIndicatorsSettings.withinDistance = !HealthIndicatorsSettings.withinDistance);
                option("Distance: " + HealthIndicatorsSettings.distance,
                    () -> HealthIndicatorsSettings.distance = next(HealthIndicatorsSettings.distance,
                        new int[] {16, 32, 64, 128, 256, 512}));
            }
            default -> {
                option("Indicator: " + onOff(HealthIndicatorsSettings.ddiEnabled),
                    () -> HealthIndicatorsSettings.ddiEnabled = !HealthIndicatorsSettings.ddiEnabled);
                option("Scale: " + HealthIndicatorsSettings.ddiScale,
                    () -> HealthIndicatorsSettings.ddiScale = next(HealthIndicatorsSettings.ddiScale,
                        new int[] {1, 2, 3, 4, 6, 8}));
                option("Colour: " + colorName(HealthIndicatorsSettings.ddiColor),
                    () -> HealthIndicatorsSettings.ddiColor = nextColor(HealthIndicatorsSettings.ddiColor));
                option("Visible: " + HealthIndicatorsSettings.ddiTime + " s",
                    () -> {
                        HealthIndicatorsSettings.ddiTime = next(HealthIndicatorsSettings.ddiTime,
                            new int[] {1, 2, 3, 4, 6, 8});
                        HealthIndicatorsSettings.ddiFadeTime = Math.min(HealthIndicatorsSettings.ddiFadeTime,
                            HealthIndicatorsSettings.ddiTime);
                    });
                option("Fade out: " + onOff(HealthIndicatorsSettings.ddiFade),
                    () -> HealthIndicatorsSettings.ddiFade = !HealthIndicatorsSettings.ddiFade);
                option("Fade time: " + HealthIndicatorsSettings.ddiFadeTime + " s",
                    () -> HealthIndicatorsSettings.ddiFadeTime = Math.min(HealthIndicatorsSettings.ddiTime,
                        next(HealthIndicatorsSettings.ddiFadeTime, new int[] {0, 1, 2, 3, 5, 7})));
            }
        }

        int navY = top() + 100;
        addDrawableChild(ButtonWidget.builder(Text.literal("< Prev"), button -> {
            page = (page + PAGE_NAMES.length - 1) % PAGE_NAMES.length;
            clearAndInit();
        }).dimensions(left(), navY, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> {
            config.save();
            client.setScreen(parent);
        }).dimensions(width / 2 - 48, navY, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Next >"), button -> {
            page = (page + 1) % PAGE_NAMES.length;
            clearAndInit();
        }).dimensions(right() + 54, navY, 96, 20).build());
    }

    private void option(String label, Runnable action) {
        int x = (slot % 2 == 0) ? left() : right();
        int y = top() + (slot / 2) * 24;
        slot++;
        addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> {
            action.run();
            config.save();
            clearAndInit();
        }).dimensions(x, y, 150, 20).build());
    }

    private static String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    private static String trim(double value) {
        String text = String.format(java.util.Locale.ROOT, "%.3f", value);
        while (text.contains(".") && (text.endsWith("0"))) {
            text = text.substring(0, text.length() - 1);
        }
        return text.endsWith(".") ? text.substring(0, text.length() - 1) : text;
    }

    private static int next(int current, int[] values) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) {
                return values[(i + 1) % values.length];
            }
        }
        return values[0];
    }

    private static double next(double current, double[] values) {
        for (int i = 0; i < values.length; i++) {
            if (Math.abs(values[i] - current) < 0.0001) {
                return values[(i + 1) % values.length];
            }
        }
        return values[0];
    }

    private static String colorName(int rgb) {
        for (int i = 0; i < COLOR_VALUES.length; i++) {
            if (COLOR_VALUES[i] == (rgb & 0xFFFFFF)) {
                return COLOR_NAMES[i];
            }
        }
        return "Custom";
    }

    private static int nextColor(int rgb) {
        for (int i = 0; i < COLOR_VALUES.length; i++) {
            if (COLOR_VALUES[i] == (rgb & 0xFFFFFF)) {
                return COLOR_VALUES[(i + 1) % COLOR_VALUES.length];
            }
        }
        return COLOR_VALUES[0];
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
            textRenderer,
            "HEALTH INDICATORS  -  " + PAGE_NAMES[page] + " (" + (page + 1) + "/" + PAGE_NAMES.length + ")",
            width / 2, top() - 22, 0xFF8CC8FF
        );
        String hint = page == 4
            ? "Arc on screen pointing at who hit you. Singleplayer worlds only."
            : "Tap a button to change it. Turn the module ON in XGui > Mods.";
        context.drawCenteredTextWithShadow(textRenderer, hint, width / 2, top() + 128, 0xFFB8BBC7);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
