package dev.xclient;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

public final class MonitorInfoProvider {
    private static long lastMonitor;
    private static int refreshRate = 60;
    private static long lastCheck;
    private MonitorInfoProvider() {}

    public static int getRefreshRate() {
        long now = System.nanoTime();
        if (now - lastCheck > 1_000_000_000L) {
            lastCheck = now;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.getWindow() != null) {
                long window = client.getWindow().getHandle();
                long monitor = GLFW.glfwGetWindowMonitor(window);
                if (monitor == 0L) {
                    int[] x = new int[1], y = new int[1];
                    GLFW.glfwGetWindowPos(window, x, y);
                    int cx = x[0] + client.getWindow().getWidth() / 2;
                    int cy = y[0] + client.getWindow().getHeight() / 2;
                    PointerBuffer monitors = GLFW.glfwGetMonitors();
                    if (monitors != null) {
                        for (int i = 0; i < monitors.limit(); i++) {
                            long candidate = monitors.get(i);
                            int[] mx = new int[1], my = new int[1];
                            GLFW.glfwGetMonitorPos(candidate, mx, my);
                            GLFWVidMode mode = GLFW.glfwGetVideoMode(candidate);
                            if (mode != null && cx >= mx[0] && cx < mx[0] + mode.width()
                                    && cy >= my[0] && cy < my[0] + mode.height()) {
                                monitor = candidate;
                                break;
                            }
                        }
                    }
                }
                if (monitor == 0L) monitor = GLFW.glfwGetPrimaryMonitor();
                if (monitor != 0L && monitor != lastMonitor) {
                    GLFWVidMode mode = GLFW.glfwGetVideoMode(monitor);
                    if (mode != null) refreshRate = Math.max(30, mode.refreshRate());
                    lastMonitor = monitor;
                }
            }
        }
        return refreshRate;
    }
}
