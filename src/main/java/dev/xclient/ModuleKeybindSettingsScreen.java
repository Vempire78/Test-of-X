package dev.xclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Shared settings screen for assigning or clearing an individual module keybind.
 */
public final class ModuleKeybindSettingsScreen extends Screen {

    private final XClientConfig config;
    private final Screen parent;
    private final String moduleName;
    private boolean waitingForKey;

    public ModuleKeybindSettingsScreen(XClientConfig config, Screen parent, String moduleName) {
        super(Text.literal("XGui - " + moduleName + " Keybind"));
        this.config = config;
        this.parent = parent;
        this.moduleName = moduleName;
    }

    @Override
    protected void init() {
        int x = width / 2 - 120;
        int y = height / 2 - 42;

        addDrawableChild(ButtonWidget.builder(
            Text.literal(waitingForKey
                ? "Press a key..."
                : "Change key: " + XClient.getModuleKeyName(moduleName)),
            button -> {
                waitingForKey = true;
                clearAndInit();
            }
        ).dimensions(x, y, 240, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Set key to None"),
            button -> {
                XClient.setModuleKeyCode(moduleName, GLFW.GLFW_KEY_UNKNOWN);
                waitingForKey = false;
                clearAndInit();
            }
        ).dimensions(x, y + 26, 240, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(x, y + 52, 240, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int panelX = width / 2 - 145;
        int panelY = height / 2 - 82;
        context.fill(panelX, panelY, panelX + 290, panelY + 164, 0xF0141924);
        context.fill(panelX, panelY, panelX + 290, panelY + 32, 0xFF202B3B);
        context.fill(panelX, panelY + 31, panelX + 290, panelY + 33, 0xFF79B8FF);
        context.drawCenteredTextWithShadow(
            textRenderer, moduleName.toUpperCase(java.util.Locale.ROOT) + " KEYBIND",
            width / 2, panelY + 11, 0xFFFFFFFF
        );
        context.drawCenteredTextWithShadow(
            textRenderer, "Current key: " + XClient.getModuleKeyName(moduleName),
            width / 2, panelY + 48, 0xFF8CC8FF
        );
        context.drawCenteredTextWithShadow(
            textRenderer,
            waitingForKey ? "Press a keyboard key (Esc cancels)" : "Backspace or Delete also sets None",
            width / 2, panelY + 137, 0xFF9EADC2
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                waitingForKey = false;
                clearAndInit();
                return true;
            }

            if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                XClient.setModuleKeyCode(moduleName, GLFW.GLFW_KEY_UNKNOWN);
            } else {
                XClient.setModuleKeyCode(moduleName, keyCode);
            }

            waitingForKey = false;
            clearAndInit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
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
