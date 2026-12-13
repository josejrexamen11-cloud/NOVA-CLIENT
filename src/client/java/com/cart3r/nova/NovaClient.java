package com.cart3r.nova;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class NovaClient implements ClientModInitializer {
    public static final String MOD_ID = "nova-client";
    public static boolean fpsEnabled = true;
    public static boolean clockEnabled = true;
    public static boolean keysEnabled = true;
    public static boolean cpsEnabled = false;
    public static boolean pingEnabled = false;
    public static int keystrokesX = 8;
    public static int keystrokesY = 48;
    private static boolean cWasDown;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "nova_hud"), NovaHud::render);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean down = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS;
            if (down && !cWasDown && client.screen == null) {
                client.setScreen(new NovaMenuScreen());
            }
            cWasDown = down;
        });
    }

    public static void toggle(String module) {
        switch (module) {
            case "FPS" -> fpsEnabled = !fpsEnabled;
            case "Clock" -> clockEnabled = !clockEnabled;
            case "Keystrokes" -> keysEnabled = !keysEnabled;
            case "CPS" -> cpsEnabled = !cpsEnabled;
            case "Ping" -> pingEnabled = !pingEnabled;
        }
    }

    public static boolean enabled(String module) {
        return switch (module) {
            case "FPS" -> fpsEnabled;
            case "Clock" -> clockEnabled;
            case "Keystrokes" -> keysEnabled;
            case "CPS" -> cpsEnabled;
            case "Ping" -> pingEnabled;
            default -> false;
        };
    }
}
