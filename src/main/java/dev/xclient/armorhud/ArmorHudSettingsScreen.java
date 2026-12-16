package dev.xclient.armorhud;

import dev.xclient.XClientConfig;
import dev.xclient.ModuleKeybindSettingsScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ArmorHudSettingsScreen extends Screen {

    private final XClientConfig config;
    private final Screen parent;

    public ArmorHudSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Armor HUD"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 115;
        int y = Math.max(34, height / 2 - 100);
        int row = 0;

        toggle(x, y, row++, "Armor pieces", ArmorHudSettings.showArmor, v -> ArmorHudSettings.showArmor = v);
        toggle(x, y, row++, "Offhand item", ArmorHudSettings.showOffHand, v -> ArmorHudSettings.showOffHand = v);
        toggle(x, y, row++, "Held item", ArmorHudSettings.showMainHand, v -> ArmorHudSettings.showMainHand = v);
        toggle(x, y, row++, "Item icons", ArmorHudSettings.showIcons, v -> ArmorHudSettings.showIcons = v);
        toggle(x, y, row++, "Low durability warning", ArmorHudSettings.showWarning, v -> ArmorHudSettings.showWarning = v);
        toggle(x, y, row++, "Reversed order", ArmorHudSettings.reversed, v -> ArmorHudSettings.reversed = v);
        toggle(x, y, row++, "Armor break sound", ArmorHudSettings.playBreakSound, v -> ArmorHudSettings.playBreakSound = v);

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Durability: " + ArmorHudSettings.durabilityDisplay.name().toLowerCase()),
            button -> {
                ArmorHudSettings.DurabilityDisplay[] all = ArmorHudSettings.DurabilityDisplay.values();
                ArmorHudSettings.durabilityDisplay = all[(ArmorHudSettings.durabilityDisplay.ordinal() + 1) % all.length];
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row, 230, 20).build());
        row++;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Orientation: " + ArmorHudSettings.orientation.name().toLowerCase()),
            button -> {
                ArmorHudSettings.Orientation[] all = ArmorHudSettings.Orientation.values();
                ArmorHudSettings.orientation = all[(ArmorHudSettings.orientation.ordinal() + 1) % all.length];
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row, 230, 20).build());
        row++;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Visibility: " + ArmorHudSettings.visibility.name().toLowerCase()),
            button -> {
                ArmorHudSettings.Visibility[] all = ArmorHudSettings.Visibility.values();
                ArmorHudSettings.visibility = all[(ArmorHudSettings.visibility.ordinal() + 1) % all.length];
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row, 230, 20).build());
        row++;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Slot size: " + ArmorHudSettings.slotSize + "  (+/-)"),
            button -> {
                ArmorHudSettings.slotSize = ArmorHudSettings.slotSize >= 40 ? 10 : ArmorHudSettings.slotSize + 2;
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row, 230, 20).build());
        row++;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Warn at " + ArmorHudSettings.warnValue + " uses or " + ArmorHudSettings.warnPercent + "%"),
            button -> {
                ArmorHudSettings.warnValue = ArmorHudSettings.warnValue >= 100 ? 0 : ArmorHudSettings.warnValue + 10;
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row, 230, 20).build());
        row++;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Module keybind settings"),
            button -> client.setScreen(new ModuleKeybindSettingsScreen(config, this, "Armor HUD"))
        ).dimensions(x, y + 24 * row + 8, 230, 20).build());
        row++;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(x, y + 24 * row + 8, 230, 20).build());
    }

    private void toggle(int x, int y, int row, String label, boolean current, java.util.function.Consumer<Boolean> setter) {
        addDrawableChild(ButtonWidget.builder(
            Text.literal(label + ": " + (current ? "ON" : "OFF")),
            button -> {
                setter.accept(!current);
                saveAndRefresh();
            }
        ).dimensions(x, y + 24 * row, 230, 20).build());
    }

    private void saveAndRefresh() {
        config.save();
        clearAndInit();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int y = Math.max(34, height / 2 - 100);
        context.drawCenteredTextWithShadow(textRenderer, "ARMOR HUD", width / 2, y - 22, 0xFF8CC8FF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
