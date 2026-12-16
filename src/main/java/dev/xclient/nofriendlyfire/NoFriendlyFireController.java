package dev.xclient.nofriendlyfire;

import dev.xclient.XClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

/**
 * Blocks your attacks on protected players and handles the two keys:
 * add/remove the player you are looking at, and clear the whole list.
 */
public final class NoFriendlyFireController {

    private static KeyBinding addRemoveKey;
    private static KeyBinding clearKey;

    private NoFriendlyFireController() {}

    public static void init() {
        if (addRemoveKey != null) {
            return;
        }
        // Separate keys, None by default. They do not toggle the module.
        addRemoveKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.xclient.nofriendlyfire.add_remove",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            KeyBinding.MISC_CATEGORY
        ));
        clearKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.xclient.nofriendlyfire.clear",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            KeyBinding.MISC_CATEGORY
        ));
        addRemoveKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(NoFriendlyFireSettings.addRemoveKeyCode));
        clearKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(NoFriendlyFireSettings.clearKeyCode));
        KeyBinding.updateKeysByCode();

        ClientTickEvents.END_CLIENT_TICK.register(NoFriendlyFireController::tick);
        ClientTickEvents.END_CLIENT_TICK.register(NoFriendlyFireCompass::tick);

        // Cancels a left click on a protected player (the hit never reaches the server).
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient() || !NoFriendlyFireSettings.enabled) {
                return ActionResult.PASS;
            }
            if (entity instanceof PlayerEntity target
                    && target != player
                    && NoFriendlyFireSettings.isFriend(target.getName().getString())) {
                if (NoFriendlyFireSettings.showMessages) {
                    message(MinecraftClient.getInstance(), "Protected: " + target.getName().getString()
                        + " is on your friends list", Formatting.YELLOW);
                }
                return ActionResult.FAIL;
            }
            return ActionResult.PASS;
        });
    }

    /** which: 0 = add/remove key, 1 = clear key. keyCode -1 = None. The caller saves the config. */
    public static void setKeyCode(int which, int keyCode) {
        if (which == 0) {
            NoFriendlyFireSettings.addRemoveKeyCode = keyCode;
            if (addRemoveKey != null) {
                addRemoveKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(keyCode));
            }
        } else {
            NoFriendlyFireSettings.clearKeyCode = keyCode;
            if (clearKey != null) {
                clearKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(keyCode));
            }
        }
        KeyBinding.updateKeysByCode();
    }

    public static String getKeyName(int which) {
        KeyBinding key = which == 0 ? addRemoveKey : clearKey;
        int code = which == 0 ? NoFriendlyFireSettings.addRemoveKeyCode : NoFriendlyFireSettings.clearKeyCode;
        if (code == GLFW.GLFW_KEY_UNKNOWN || key == null) {
            return "None";
        }
        return key.getBoundKeyLocalizedText().getString();
    }

    private static void tick(MinecraftClient client) {
        if (addRemoveKey == null) {
            return;
        }
        boolean usable = NoFriendlyFireSettings.enabled && client.player != null && client.world != null;

        while (addRemoveKey.wasPressed()) {
            if (usable && client.currentScreen == null) {
                addOrRemoveLookedAt(client);
            }
        }
        while (clearKey.wasPressed()) {
            if (usable && client.currentScreen == null) {
                clearAll(client);
            }
        }
    }

    private static void addOrRemoveLookedAt(MinecraftClient client) {
        if (client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity target
                && target != client.player) {
            String name = target.getName().getString();
            if (NoFriendlyFireSettings.remove(name)) {
                message(client, "Removed " + name + " from your friends list", Formatting.RED);
            } else {
                NoFriendlyFireSettings.add(name);
                message(client, "Added " + name + " to your friends list", Formatting.GREEN);
            }
            XClient.config().save();
        } else {
            message(client, "Look at a player first", Formatting.GRAY);
        }
    }

    private static void clearAll(MinecraftClient client) {
        int count = NoFriendlyFireSettings.friends.size();
        NoFriendlyFireSettings.friends.clear();
        XClient.config().save();
        message(client, "Friends list cleared (" + count + " removed)", Formatting.RED);
    }

    private static void message(MinecraftClient client, String text, Formatting color) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal("[No Friendly Fire] " + text).formatted(color), true);
            // Keep the compass from covering this message right away.
            NoFriendlyFireCompass.holdMessage(40);
        }
    }
}
