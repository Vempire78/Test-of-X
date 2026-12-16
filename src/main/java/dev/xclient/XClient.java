
package dev.xclient;

import java.util.LinkedHashMap;
import java.util.Map;
import dev.xclient.shield.ShieldFixesController;
import dev.xclient.armorhud.ArmorHudRenderer;
import dev.xclient.coordinates.CoordinatesRenderer;
import dev.xclient.keystrokes.KeystrokesRenderer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

import org.lwjgl.glfw.GLFW;

public final class XClient implements ClientModInitializer {

    private static final ModuleManager MODULES = new ModuleManager();
    private static final XClientConfig CONFIG = new XClientConfig();

    private static KeyBinding openMenuKey;
    private static KeyBinding zoomKey;
    private static KeyBinding brightnessKey;
    private static final Map<String, KeyBinding> moduleKeys = new LinkedHashMap<>();
    private static boolean zoomToggled;
    private static boolean brightnessToggled;
    private static boolean brightnessActive;

    // Cached HUD text: rebuilt only when the shown number changes, not every frame.
    private static int lastFps = -1;
    private static String fpsText = "";
    private static final String[] TIMER_CACHE = new String[6000];

    /** Opens the XGui hub. Used by the title and pause screen X button. */
    public static XGuiMainScreen openGui() {
        return new XGuiMainScreen(MODULES, CONFIG);
    }

    @Override
    public void onInitializeClient() {
        CONFIG.load();
        MODULES.load(CONFIG);

        openMenuKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.xclient.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.MISC_CATEGORY
            )
        );

        zoomKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.xclient.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                KeyBinding.MISC_CATEGORY
            )
        );
        zoomKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(CONFIG.zoomKeyCode));
        KeyBinding.updateKeysByCode();

        brightnessKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.xclient.brightness",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                KeyBinding.MISC_CATEGORY
            )
        );

        brightnessKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(CONFIG.brightnessKeyCode));
        KeyBinding.updateKeysByCode();

        registerModuleKeybind("HitBox", "key.xclient.module.hitbox");
        registerModuleKeybind("Auto Sprint Fix", "key.xclient.module.auto_sprint_fix");
        registerModuleKeybind("Armor HUD", "key.xclient.module.armor_hud");
        registerModuleKeybind("Crosshair Indicator", "key.xclient.module.crosshair");
        registerModuleKeybind("Keystrokes", "key.xclient.module.keystrokes");
        registerModuleKeybind("Motion Blur", "key.xclient.module.motion_blur");
        registerModuleKeybind("Rescale", "key.xclient.module.rescale");
        registerModuleKeybind("Shield Status", "key.xclient.module.shield_status");
        registerModuleKeybind("Health Indicators", "key.xclient.module.health_indicators");
        registerModuleKeybind("No Friendly Fire", "key.xclient.module.no_friendly_fire");
        KeyBinding.updateKeysByCode();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new XGuiMainScreen(MODULES, CONFIG));
                }
            }
            if (MODULES.isEnabled("Zoom") && client.player != null
                    && client.currentScreen == null) {
                if (CONFIG.zoomToggleMode) {
                    while (zoomKey.wasPressed()) {
                        zoomToggled = !zoomToggled;
                    }
                } else {
                    zoomToggled = zoomKey.isPressed();
                }
            } else {
                zoomToggled = false;
                while (zoomKey.wasPressed()) {
                    // Clear queued presses while zoom is unavailable.
                }
            }


            if (!MODULES.isEnabled("Brightness") || client.player == null) {
                brightnessToggled = false;
                while (brightnessKey.wasPressed()) {
                    // Clear queued presses while the module is unavailable.
                }
            } else if (client.currentScreen == null) {
                if (CONFIG.brightnessToggleMode) {
                    while (brightnessKey.wasPressed()) {
                        brightnessToggled = !brightnessToggled;
                    }
                } else {
                    brightnessToggled = brightnessKey.isPressed();
                    while (brightnessKey.wasPressed()) {
                        // Consume queued key presses in hold mode.
                    }
                }
            } else {
                while (brightnessKey.wasPressed()) {
                    // Do not queue a toggle while a GUI is open.
                }
                if (!CONFIG.brightnessToggleMode) {
                    brightnessToggled = false;
                }
            }
            brightnessActive = brightnessToggled && MODULES.isEnabled("Brightness");

            boolean moduleKeyChanged = false;
            for (Map.Entry<String, KeyBinding> entry : moduleKeys.entrySet()) {
                boolean pressedInGame = false;
                while (entry.getValue().wasPressed()) {
                    if (client.currentScreen == null && client.player != null) {
                        pressedInGame = true;
                    }
                }
                if (pressedInGame) {
                    for (ClientModule module : MODULES.all()) {
                        if (module.name().equals(entry.getKey())) {
                            module.toggle();
                            moduleKeyChanged = true;
                            break;
                        }
                    }
                }
            }
            if (moduleKeyChanged) {
                MODULES.save(CONFIG);
            }

            if (client.world != null && client.player != null) {
                ShieldFixesController.tick(client.world, client.player);
            }
            BrightnessController.update(
                client.options,
                brightnessActive,
                CONFIG.brightnessLevel
            );
        });

        HudRenderCallback.EVENT.register(
            (context, tickCounter) -> renderHud(context)
        );

    }



    private static void registerModuleKeybind(String moduleName, String translationKey) {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                translationKey,
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                KeyBinding.MISC_CATEGORY
            )
        );
        key.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(CONFIG.getModuleKeyCode(moduleName)));
        moduleKeys.put(moduleName, key);
    }

    private void renderHud(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null
                || mc.world == null
                || mc.options.hudHidden) {
            return;
        }

        int color = 0xFF000000 | (CONFIG.hudColor & 0xFFFFFF);

        if (MODULES.isEnabled("FPS")) {
            int fps = mc.getCurrentFps();
            if (fps != lastFps) {
                lastFps = fps;
                fpsText = "FPS: " + fps;
            }
            drawText(
                context,
                fpsText,
                CONFIG.fpsX,
                CONFIG.fpsY,
                color
            );
        }

        if (MODULES.isEnabled("Coordinates")) {
            CoordinatesRenderer.render(
                context,
                mc,
                CONFIG.coordsX,
                CONFIG.coordsY,
                color
            );
        }

        if (MODULES.isEnabled("Armor Status")) {
            renderArmor(context, mc, color);
        }

        if (MODULES.isEnabled("Potion Effects")) {
            renderPotions(context, mc, color);
        }

        if (MODULES.isEnabled("Armor HUD")) {
            ArmorHudRenderer.render(context, mc);
        }

        if (MODULES.isEnabled("Keystrokes")) {
            KeystrokesRenderer.render(context, mc, CONFIG);
        }

        if (MODULES.isEnabled("SMP Info")) {
            renderInfo(context, mc, color);
        }
    }

    private void drawText(
            DrawContext context,
            String message,
            int x,
            int y,
            int color) {

        MinecraftClient mc = MinecraftClient.getInstance();

        context.drawText(
            mc.textRenderer,
            message,
            x,
            y,
            color,
            true
        );
    }

    private void renderArmor(
            DrawContext context,
            MinecraftClient mc,
            int color) {

        int x = CONFIG.armorX;
        int y = CONFIG.armorY;

        EquipmentSlot[] slots = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
        };

        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);

            // Do not render empty armor slots.
            if (stack.isEmpty()) {
                continue;
            }

            // Draw only the equipped armor icon.
            context.drawItem(stack, x, y - 2);

            if (stack.isDamageable()) {
                int max = stack.getMaxDamage();
                int remaining = Math.max(0, max - stack.getDamage());

                int durabilityColor;
                if (remaining <= 100) {
                    durabilityColor = 0xFFFF5555;
                } else if (remaining <= max / 2) {
                    durabilityColor = 0xFFFFFF55;
                } else {
                    durabilityColor = 0xFF55FF55;
                }

                drawText(
                    context,
                    Integer.toString(remaining),
                    x + 20,
                    y,
                    durabilityColor
                );
            }

            y += 18;
        }
    }

    private void renderPotions(
            DrawContext context,
            MinecraftClient mc,
            int color) {

        int y = CONFIG.potionY;

        for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
            int durationTicks = effect.getDuration();

            String timer;
            if (durationTicks < 0) {
                timer = "∞";
            } else {
                timer = timerText(durationTicks / 20);
            }

            // Uses Minecraft's status-effect atlas, so active resource packs
            // can replace the potion/effect icon textures.
            Sprite sprite = mc.getStatusEffectSpriteManager()
                .getSprite(effect.getEffectType());

            context.drawSpriteStretched(
                RenderLayer::getGuiTextured,
                sprite,
                CONFIG.potionX,
                y - 2,
                12,
                12
            );

            // Icon + timer only: no effect name or amplifier text.
            drawText(
                context,
                timer,
                CONFIG.potionX + 16,
                y,
                color
            );

            y += 14;
        }
    }

    /** "m:ss" text for a number of seconds, built once per value and reused. */
    private static String timerText(int seconds) {
        if (seconds < 0 || seconds >= TIMER_CACHE.length) {
            return (seconds / 60) + (seconds % 60 < 10 ? ":0" : ":") + (seconds % 60);
        }
        String text = TIMER_CACHE[seconds];
        if (text == null) {
            text = (seconds / 60) + (seconds % 60 < 10 ? ":0" : ":") + (seconds % 60);
            TIMER_CACHE[seconds] = text;
        }
        return text;
    }

    private void renderDurability(
            DrawContext context,
            MinecraftClient mc,
            int color) {

        ItemStack stack = mc.player.getMainHandStack();

        if (stack.isEmpty()) {
            return;
        }

        String line = stack.getName().getString();

        if (stack.isDamageable()) {
            int remaining =
                stack.getMaxDamage() - stack.getDamage();

            line += " " + remaining
                + "/" + stack.getMaxDamage();
        }

        drawText(
            context,
            line,
            CONFIG.durabilityX,
            CONFIG.durabilityY,
            color
        );
    }

    private void renderKeys(
            DrawContext context,
            MinecraftClient mc,
            int color) {

        int x = CONFIG.keysX;
        int y = CONFIG.keysY;

        String w = keyLabel(
            mc.options.forwardKey.isPressed(), "W"
        );

        String a = keyLabel(
            mc.options.leftKey.isPressed(), "A"
        );

        String s = keyLabel(
            mc.options.backKey.isPressed(), "S"
        );

        String d = keyLabel(
            mc.options.rightKey.isPressed(), "D"
        );

        drawText(context, "   [" + w + "]", x, y, color);

        drawText(
            context,
            "[" + a + "] [" + s + "] [" + d + "]",
            x,
            y + 12,
            color
        );

        drawText(
            context,
            "Jump: "
                + keyLabel(mc.options.jumpKey.isPressed(), "ON")
                + "  Sneak: "
                + keyLabel(mc.options.sneakKey.isPressed(), "ON"),
            x,
            y + 24,
            color
        );
    }

    private String keyLabel(boolean pressed, String label) {
        return pressed ? "§a" + label + "§r" : label;
    }

    private void renderInfo(
            DrawContext context,
            MinecraftClient mc,
            int color) {

        String server = "Singleplayer";

        if (mc.getCurrentServerEntry() != null) {
            server = mc.getCurrentServerEntry().address;
        }

        drawText(
            context,
            "Server: " + server,
            CONFIG.infoX,
            CONFIG.infoY,
            color
        );

        if (mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler()
                .getPlayerListEntry(mc.player.getUuid());

            if (entry != null) {
                drawText(
                    context,
                    "Ping: " + entry.getLatency() + " ms",
                    CONFIG.infoX,
                    CONFIG.infoY + 12,
                    color
                );
            }
        }
    }

    public static XClientConfig config() {
        return CONFIG;
    }

    /** Lets the No Friendly Fire screen switch its own module on and off. */
    public static ModuleManager modules() {
        return MODULES;
    }

    public static void setZoomKeyCode(int keyCode) {
        CONFIG.zoomKeyCode = keyCode;
        if (zoomKey != null) {
            zoomKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(keyCode));
            KeyBinding.updateKeysByCode();
        }
        CONFIG.save();
    }

    public static String getZoomKeyName() {
        return zoomKey == null ? "C" : zoomKey.getBoundKeyLocalizedText().getString();
    }

    public static boolean isZoomRequested() {
        return zoomToggled && MODULES.isEnabled("Zoom");
    }

    public static double getZoomMultiplier() {
        return CONFIG.zoomMultiplier;
    }

    public static void setBrightnessKeyCode(int keyCode) {
        CONFIG.brightnessKeyCode = keyCode;
        if (brightnessKey != null) {
            brightnessKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(keyCode));
            KeyBinding.updateKeysByCode();
        }
        CONFIG.save();
    }

    public static String getBrightnessKeyName() {
        if (CONFIG.brightnessKeyCode == GLFW.GLFW_KEY_UNKNOWN) {
            return "None";
        }
        return brightnessKey == null ? "B" : brightnessKey.getBoundKeyLocalizedText().getString();
    }

    public static void setModuleKeyCode(String moduleName, int keyCode) {
        CONFIG.setModuleKeyCode(moduleName, keyCode);
        KeyBinding key = moduleKeys.get(moduleName);
        if (key != null) {
            key.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(keyCode));
            KeyBinding.updateKeysByCode();
        }
    }

    public static String getModuleKeyName(String moduleName) {
        if (CONFIG.getModuleKeyCode(moduleName) == GLFW.GLFW_KEY_UNKNOWN) {
            return "None";
        }
        KeyBinding key = moduleKeys.get(moduleName);
        return key == null ? "None" : key.getBoundKeyLocalizedText().getString();
    }

    public static boolean isBrightnessActive() {
        return brightnessActive;
    }

    public static boolean isTotemTweaksEnabled() {
        return MODULES.isEnabled("Totem Tweaks");
    }

    public static boolean isShieldFixesEnabled() {
        return MODULES.isEnabled("Shield Fixes");
    }

    public static boolean isAutoSprintFixEnabled() {
        return MODULES.isEnabled("Auto Sprint Fix");
    }

    public static XClientConfig totemConfig() {
        return CONFIG;
    }


}









                
