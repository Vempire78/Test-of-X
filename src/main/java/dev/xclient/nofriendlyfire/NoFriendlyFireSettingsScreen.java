package dev.xclient.nofriendlyfire;

import dev.xclient.XClient;
import dev.xclient.XClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/**
 * Main No Friendly Fire screen (same layout as the original mod's screen):
 * Protected Players list on the left, name box with Add / Remove / Clear on the right,
 * Enable / Disable at the bottom. A "Keys and options" button opens the keybind screen.
 */
public final class NoFriendlyFireSettingsScreen extends Screen {

    private static final String WEBSITE = "https://modrinth.com/mod/friendguard";
    private static final int ROW_HEIGHT = 12;

    private final XClientConfig config;
    private final Screen parent;
    private TextFieldWidget field;
    private int scroll;
    private int listLeft;
    private int listTop;
    private int listWidth;
    private int visibleRows;
    private String status = "";

    public NoFriendlyFireSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - No Friendly Fire"));
        this.config = config;
        this.parent = parent;
    }

    private boolean moduleEnabled() {
        return NoFriendlyFireSettings.enabled;
    }

    private void setModuleEnabled(boolean value) {
        for (var module : XClient.modules().all()) {
            if (module.name().equals("No Friendly Fire")) {
                module.setEnabled(value);
            }
        }
        XClient.modules().save(config);
    }

    @Override
    protected void init() {
        int rightX = width / 2 + 10;
        int rightW = Math.min(170, width / 2 - 24);
        int top = Math.max(40, (height - 196) / 2 + 14);

        // Left: protected players list with scroll buttons.
        listLeft = 40;
        listTop = top + 4;
        listWidth = Math.max(60, width / 2 - 60);
        visibleRows = Math.max(3, (height - listTop - 40) / ROW_HEIGHT);

        addDrawableChild(ButtonWidget.builder(Text.literal("\u25B2"), button -> scroll(-1))
            .dimensions(12, top, 20, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("\u25BC"), button -> scroll(1))
            .dimensions(12, Math.min(height - 54, top + 150), 20, 20).build());

        // Right: name box and actions.
        String keep = field == null ? "" : field.getText();
        field = new TextFieldWidget(textRenderer, rightX, top + 12, rightW, 20, Text.literal("Player name"));
        field.setMaxLength(16);
        field.setText(keep);
        addDrawableChild(field);

        int y = top + 38;
        addDrawableChild(ButtonWidget.builder(Text.literal("Add Player"), button -> addPlayer())
            .dimensions(rightX, y, rightW, 20).build());
        y += 22;
        addDrawableChild(ButtonWidget.builder(Text.literal("Remove Player"), button -> removePlayer())
            .dimensions(rightX, y, rightW, 20).build());
        y += 22;
        addDrawableChild(ButtonWidget.builder(Text.literal("Clear List"), button -> clearList())
            .dimensions(rightX, y, rightW, 20).build());
        y += 22;
        addDrawableChild(ButtonWidget.builder(Text.literal("Keys and options"),
            button -> client.setScreen(new NoFriendlyFireOptionsScreen(config, this)))
            .dimensions(rightX, y, rightW, 20).build());
        y += 22;
        int half = (rightW - 4) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Website"), button -> copyWebsite())
            .dimensions(rightX, y, half, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> {
            config.save();
            client.setScreen(parent);
        }).dimensions(rightX + half + 4, y, half, 20).build());
        y += 34;

        ButtonWidget enable = ButtonWidget.builder(Text.literal("Enable"), button -> {
            setModuleEnabled(true);
            clearAndInit();
        }).dimensions(rightX, y, half, 20).build();
        enable.active = !moduleEnabled();
        addDrawableChild(enable);
        ButtonWidget disable = ButtonWidget.builder(Text.literal("Disable"), button -> {
            setModuleEnabled(false);
            clearAndInit();
        }).dimensions(rightX + half + 4, y, half, 20).build();
        disable.active = moduleEnabled();
        addDrawableChild(disable);
    }

    private void scroll(int amount) {
        int max = Math.max(0, NoFriendlyFireSettings.friends.size() - visibleRows);
        scroll = Math.max(0, Math.min(max, scroll + amount));
    }

    private void addPlayer() {
        String name = field.getText().trim();
        if (name.isEmpty()) {
            status = "Type a player name first.";
        } else if (NoFriendlyFireSettings.add(name)) {
            config.save();
            status = "Added " + name + ".";
            field.setText("");
        } else {
            status = name + " is already protected.";
        }
    }

    private void removePlayer() {
        String name = field.getText().trim();
        if (name.isEmpty()) {
            status = "Type or tap a name to remove.";
        } else if (NoFriendlyFireSettings.remove(name)) {
            config.save();
            status = "Removed " + name + ".";
            field.setText("");
            scroll(0);
        } else {
            status = name + " is not in the list.";
        }
    }

    private void clearList() {
        int count = NoFriendlyFireSettings.friends.size();
        NoFriendlyFireSettings.friends.clear();
        config.save();
        scroll = 0;
        status = "List cleared (" + count + " removed).";
    }

    private void copyWebsite() {
        client.keyboard.setClipboard(WEBSITE);
        status = "Link copied to the clipboard.";
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Tap a name in the list to put it in the name box.
        if (mouseX >= listLeft && mouseX <= listLeft + listWidth && mouseY >= listTop + 14) {
            int row = (int) ((mouseY - (listTop + 14)) / ROW_HEIGHT);
            int index = scroll + row;
            if (row >= 0 && row < visibleRows && index < NoFriendlyFireSettings.friends.size()) {
                field.setText(NoFriendlyFireSettings.friends.get(index));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX < width / 2.0) {
            scroll(verticalAmount > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "No Friendly Fire: Don't Damage Your Friend",
            width / 2, 8, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Prevent accidentally damaging your friend.",
            width / 2, 20, 0xFFB8BBC7);

        int rightX = width / 2 + 10;
        int top = Math.max(40, (height - 196) / 2 + 14);

        context.drawText(textRenderer, "Protected Players:", listLeft, listTop, 0xFF55FF55, true);
        var friends = NoFriendlyFireSettings.friends;
        for (int i = 0; i < visibleRows; i++) {
            int index = scroll + i;
            if (index >= friends.size()) {
                break;
            }
            int rowY = listTop + 14 + i * ROW_HEIGHT;
            String name = friends.get(index);
            if (name.equalsIgnoreCase(field == null ? "" : field.getText().trim())) {
                context.fill(listLeft - 2, rowY - 2, listLeft + listWidth, rowY + ROW_HEIGHT - 2, 0x55FFFFFF);
            }
            context.drawText(textRenderer, name, listLeft, rowY, 0xFFFFFFFF, true);
        }

        context.drawText(textRenderer, "Player Name:", rightX, top, 0xFFFFFFFF, true);
        context.drawText(textRenderer, "Mod Settings", rightX, top + 38 + 22 * 4 + 20, 0xFFFFFFFF, true);
        if (!status.isEmpty()) {
            context.drawText(textRenderer, status, listLeft, height - 14, 0xFFFFD166, true);
        }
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
