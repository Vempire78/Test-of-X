package dev.xclient.nofriendlyfire;

import dev.xclient.ModuleKeybindSettingsScreen;
import dev.xclient.XClient;
import dev.xclient.XClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Keys and options of No Friendly Fire (opened from the main No Friendly Fire screen). */
public final class NoFriendlyFireOptionsScreen extends Screen {

    private final XClientConfig config;
    private final Screen parent;
    /** -1 = not waiting, 0 = add/remove key, 1 = clear key. */
    private int waitingFor = -1;

    public NoFriendlyFireOptionsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - No Friendly Fire keys"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 115;
        int y = Math.max(30, height / 2 - 72);
        int row = 0;

        keyRow(x, y + 24 * row++, 0, "Add/Remove key: ");
        keyRow(x, y + 24 * row++, 1, "Clear list key: ");

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Toggle module key: " + XClient.getModuleKeyName("No Friendly Fire")),
            button -> client.setScreen(new ModuleKeybindSettingsScreen(config, this, "No Friendly Fire"))
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Compass: " + (NoFriendlyFireSettings.compass ? "ON" : "OFF")),
            button -> {
                NoFriendlyFireSettings.compass = !NoFriendlyFireSettings.compass;
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Messages: " + (NoFriendlyFireSettings.showMessages ? "ON" : "OFF")),
            button -> {
                NoFriendlyFireSettings.showMessages = !NoFriendlyFireSettings.showMessages;
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> {
                config.save();
                client.setScreen(parent);
            }
        ).dimensions(x, y + 24 * row + 6, 230, 20).build());
    }

    private void keyRow(int x, int y, int which, String label) {
        addDrawableChild(ButtonWidget.builder(
            Text.literal(waitingFor == which ? "Press a key..." : label + NoFriendlyFireController.getKeyName(which)),
            button -> {
                waitingFor = which;
                clearAndInit();
            }
        ).dimensions(x, y, 180, 20).build());
        addDrawableChild(ButtonWidget.builder(
            Text.literal("None"),
            button -> {
                waitingFor = -1;
                setKey(which, GLFW.GLFW_KEY_UNKNOWN);
                clearAndInit();
            }
        ).dimensions(x + 184, y, 46, 20).build());
    }

    private void setKey(int which, int keyCode) {
        NoFriendlyFireController.setKeyCode(which, keyCode);
        config.save();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingFor >= 0) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                waitingFor = -1;
                clearAndInit();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                setKey(waitingFor, GLFW.GLFW_KEY_UNKNOWN);
            } else {
                setKey(waitingFor, keyCode);
            }
            waitingFor = -1;
            clearAndInit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int y = Math.max(30, height / 2 - 72);
        context.drawCenteredTextWithShadow(textRenderer, "NO FRIENDLY FIRE - KEYS", width / 2, y - 18, 0xFF8CC8FF);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
            textRenderer,
            waitingFor >= 0
                ? "Press a keyboard key (Esc cancels, Backspace = None)"
                : "Add/Remove key: look at a player and press it. Keys are None by default.",
            width / 2, y + 24 * 5 + 32, waitingFor >= 0 ? 0xFFFFD166 : 0xFF9EADC2
        );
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
