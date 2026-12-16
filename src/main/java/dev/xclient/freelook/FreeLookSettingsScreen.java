package dev.xclient.freelook;

import dev.xclient.XClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class FreeLookSettingsScreen extends Screen {

    private final XClientConfig config;
    private final Screen parent;
    private boolean waitingForKey;

    public FreeLookSettingsScreen(XClientConfig config, Screen parent) {
        super(Text.literal("XGui - Free Look"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 115;
        int y = Math.max(30, height / 2 - 84);
        int row = 0;

        addDrawableChild(ButtonWidget.builder(
            Text.literal(waitingForKey ? "Press a key..." : "Change key: " + FreeLookController.getKeyName()),
            button -> {
                waitingForKey = true;
                clearAndInit();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Set key to None"),
            button -> {
                waitingForKey = false;
                setKey(GLFW.GLFW_KEY_UNKNOWN);
                clearAndInit();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Activation: " + (FreeLookSettings.toggleMode ? "Toggle" : "Hold")),
            button -> {
                FreeLookSettings.toggleMode = !FreeLookSettings.toggleMode;
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Camera: " + perspectiveName()),
            button -> {
                FreeLookSettings.nextPerspective();
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Head turn limit: " + yawLimitName()),
            button -> {
                FreeLookSettings.nextYawLimit();
                config.save();
                clearAndInit();
            }
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Disabled servers"),
            button -> client.setScreen(new FreeLookBlockedServersScreen(config, this))
        ).dimensions(x, y + 24 * row++, 230, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Back"),
            button -> client.setScreen(parent)
        ).dimensions(x, y + 24 * row + 6, 230, 20).build());
    }

    private void setKey(int keyCode) {
        FreeLookController.setKeyCode(keyCode);
        config.save();
    }

    private static String perspectiveName() {
        return switch (FreeLookSettings.perspective) {
            case FreeLookSettings.PERSPECTIVE_FIRST -> "First person";
            case FreeLookSettings.PERSPECTIVE_FRONT -> "Front (second person)";
            default -> "Back (third person)";
        };
    }

    private static String yawLimitName() {
        return FreeLookSettings.maxHeadYaw >= 360.0F
            ? "Full"
            : (int) FreeLookSettings.maxHeadYaw + " deg";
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
                setKey(GLFW.GLFW_KEY_UNKNOWN);
            } else {
                setKey(keyCode);
            }
            waitingForKey = false;
            clearAndInit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int y = Math.max(30, height / 2 - 84);
        context.drawCenteredTextWithShadow(textRenderer, "FREE LOOK", width / 2, y - 18, 0xFF8CC8FF);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
            textRenderer,
            waitingForKey
                ? "Press a keyboard key (Esc cancels, Backspace = None)"
                : "Key is None by default. Enable the module to use it.",
            width / 2, y + 24 * 7 + 14, waitingForKey ? 0xFFFFD166 : 0xFF9EADC2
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
