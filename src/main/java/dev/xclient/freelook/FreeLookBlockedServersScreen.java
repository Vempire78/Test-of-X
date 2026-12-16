package dev.xclient.freelook;

import dev.xclient.XClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Servers where Free Look is turned off. Ported from Freelook's DisabledServerScreen. */
public final class FreeLookBlockedServersScreen extends Screen {

    private final XClientConfig config;
    private final Screen parent;
    private TextFieldWidget addressField;

    public FreeLookBlockedServersScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Free Look Disabled Servers"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int top = 40;

        addressField = new TextFieldWidget(textRenderer, cx - 100, top, 200, 20, Text.literal("Server address"));
        addressField.setMaxLength(100);
        addDrawableChild(addressField);

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Add server"),
            button -> {
                String address = addressField.getText().trim();
                if (!address.isEmpty() && !FreeLookSettings.blockedServers.contains(address)) {
                    FreeLookSettings.blockedServers.add(address);
                    changed();
                }
            }
        ).dimensions(cx - 100, top + 24, 200, 20).build());

        int listTop = top + 54;
        int maxRows = Math.max(1, (height - 44 - listTop) / 24);
        int shown = Math.min(FreeLookSettings.blockedServers.size(), maxRows);
        for (int i = 0; i < shown; i++) {
            String address = FreeLookSettings.blockedServers.get(i);
            int rowY = listTop + i * 24;

            ButtonWidget label = ButtonWidget.builder(Text.literal(address), button -> { })
                .dimensions(cx - 100, rowY, 140, 20).build();
            label.active = false;
            addDrawableChild(label);

            addDrawableChild(ButtonWidget.builder(
                Text.literal("Remove"),
                button -> {
                    FreeLookSettings.blockedServers.remove(address);
                    changed();
                }
            ).dimensions(cx + 45, rowY, 55, 20).build());
        }

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(cx - 100, height - 30, 200, 20).build());
    }

    private void changed() {
        config.save();
        FreeLookController.refreshBlocked(client);
        clearAndInit();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "FREE LOOK DISABLED SERVERS", width / 2, 24, 0xFF8CC8FF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
