package dev.xclient.freelook;

import java.util.Locale;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Registers the Free Look key and starts and stops free look.
 * Ported from Freelook by Celibistrial (AGPL-3.0).
 * Hold mode: free look while the key is held. Toggle mode: press to start, press again to stop.
 */
public final class FreeLookController {

    private static final Logger LOGGER = LoggerFactory.getLogger("XClient FreeLook");

    private static KeyBinding key;
    private static int waitingTicks;
    private static boolean hookFailed;
    private static Perspective previous = Perspective.FIRST_PERSON;

    private FreeLookController() {}

    public static void init() {
        if (key != null) {
            return;
        }
        // Separate key, None by default. It starts free look, it does not toggle the module.
        key = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.xclient.freelook",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                KeyBinding.MISC_CATEGORY
            )
        );
        key.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(FreeLookSettings.keyCode));
        KeyBinding.updateKeysByCode();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> refreshBlocked(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FreeLookSettings.blocked = false);
        ClientTickEvents.END_CLIENT_TICK.register(FreeLookController::tick);
    }

    /** Binds a new key (GLFW key code, -1 = None). The caller saves the config. */
    public static void setKeyCode(int keyCode) {
        FreeLookSettings.keyCode = keyCode;
        if (key != null) {
            key.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(keyCode));
            KeyBinding.updateKeysByCode();
        }
    }

    public static String getKeyName() {
        if (FreeLookSettings.keyCode == GLFW.GLFW_KEY_UNKNOWN || key == null) {
            return "None";
        }
        return key.getBoundKeyLocalizedText().getString();
    }

    /** Re-checks the current server against the blocked list. */
    public static void refreshBlocked(MinecraftClient client) {
        boolean blocked = false;
        ServerInfo server = client.getCurrentServerEntry();
        if (server != null && server.address != null) {
            String address = server.address.toLowerCase(Locale.ROOT);
            for (String entry : FreeLookSettings.blockedServers) {
                if (address.contains(entry.toLowerCase(Locale.ROOT))) {
                    blocked = true;
                    break;
                }
            }
        }
        FreeLookSettings.blocked = blocked;
    }

    private static void tick(MinecraftClient client) {
        if (key == null) {
            return;
        }

        boolean usable = FreeLookSettings.enabled
            && !hookFailed
            && !FreeLookSettings.blocked
            && client.player != null
            && client.world != null;

        if (!usable) {
            if (FreeLookState.active) {
                stop(client);
            }
            while (key.wasPressed()) {
                // Drop queued presses while Free Look is unavailable.
            }
            return;
        }

        // Safety: if the camera mixin never used the angles, mouse input would be stuck. Turn Free Look off.
        if (FreeLookState.active && !FreeLookState.cameraApplied && ++waitingTicks > 40) {
            LOGGER.error("Free Look camera mixin did not apply, turning Free Look off");
            hookFailed = true;
            stop(client);
            return;
        }

        if (!FreeLookSettings.toggleMode) {
            boolean down = key.isPressed();
            if (!FreeLookState.active && down && client.currentScreen == null) {
                start(client);
            } else if (FreeLookState.active && !down) {
                stop(client);
            }
            while (key.wasPressed()) {
                // Consume queued presses in hold mode.
            }
        } else {
            while (key.wasPressed()) {
                if (client.currentScreen != null) {
                    continue;
                }
                if (FreeLookState.active) {
                    stop(client);
                } else {
                    start(client);
                }
            }
        }
    }

    private static void start(MinecraftClient client) {
        waitingTicks = 0;
        previous = client.options.getPerspective();
        FreeLookState.begin(client.player.getYaw(), client.player.getPitch());
        // Only switch camera when in first person, switching from third person looks odd.
        if (previous == Perspective.FIRST_PERSON) {
            client.options.setPerspective(requestedPerspective());
        }
    }

    private static void stop(MinecraftClient client) {
        FreeLookState.end();
        client.options.setPerspective(previous);
    }

    private static Perspective requestedPerspective() {
        return switch (FreeLookSettings.perspective) {
            case FreeLookSettings.PERSPECTIVE_FIRST -> Perspective.FIRST_PERSON;
            case FreeLookSettings.PERSPECTIVE_FRONT -> Perspective.THIRD_PERSON_FRONT;
            default -> Perspective.THIRD_PERSON_BACK;
        };
    }
}
