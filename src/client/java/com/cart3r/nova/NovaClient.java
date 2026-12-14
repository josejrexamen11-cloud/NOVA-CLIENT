package com.cart3r.nova;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public final class NovaClient implements ClientModInitializer {
    public static final String MOD_ID = "nova-client";
    public static boolean fpsEnabled = true;
    public static boolean clockEnabled = true;
    public static boolean keysEnabled = true;
    public static boolean cpsEnabled = true;
    public static boolean pingEnabled = true;
    public static boolean armorEnabled = true;
    public static boolean potionsEnabled = true;
    public static boolean totemsEnabled = true;
    public static final String[] HUD_MODULES = {"FPS", "Clock", "Keystrokes", "CPS", "Ping", "Armor", "Potions", "Totems"};
    public static final int[] hudX = {8, 8, 8, 8, 8, 8, 8, 8};
    public static final int[] hudY = {8, 27, 48, 260, 46, 65, 110, 84};
    public static final float[] hudScale = {1f, 1f, 1f, 1f, 1f, 1f, 1f, 1f};
    public static int keystrokesX = 8;
    public static int keystrokesY = 48;
    public static int leftCps;
    public static int rightCps;

    private static boolean cWasDown;
    private static boolean leftWasDown;
    private static boolean rightWasDown;
    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static final Deque<Long> rightClicks = new ArrayDeque<>();

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "nova_hud"), NovaHud::render);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long window = client.getWindow().handle();
            boolean down = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS;

            // C toggles only the NOVA menu; it does not close unrelated screens.
            if (down && !cWasDown) {
                if (client.screen == null) {
                    client.setScreen(new NovaMenuScreen());
                } else if (client.screen instanceof NovaMenuScreen) {
                    client.setScreen(null);
                }
            }
            cWasDown = down;

            boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
            long now = System.currentTimeMillis();
            if (leftDown && !leftWasDown) leftClicks.addLast(now);
            if (rightDown && !rightWasDown) rightClicks.addLast(now);
            leftWasDown = leftDown;
            rightWasDown = rightDown;

            trimClicks(leftClicks, now);
            trimClicks(rightClicks, now);
            leftCps = leftClicks.size();
            rightCps = rightClicks.size();
        });
    }

    private static void trimClicks(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.removeFirst();
    }

    public static void toggle(String module) {
        switch (module) {
            case "FPS" -> fpsEnabled = !fpsEnabled;
            case "Clock" -> clockEnabled = !clockEnabled;
            case "Keystrokes" -> keysEnabled = !keysEnabled;
            case "CPS" -> cpsEnabled = !cpsEnabled;
            case "Ping" -> pingEnabled = !pingEnabled;
            case "Armor" -> armorEnabled = !armorEnabled;
            case "Potions" -> potionsEnabled = !potionsEnabled;
            case "Totems" -> totemsEnabled = !totemsEnabled;
        }
    }

    public static boolean enabled(String module) {
        return switch (module) {
            case "FPS" -> fpsEnabled;
            case "Clock" -> clockEnabled;
            case "Keystrokes" -> keysEnabled;
            case "CPS" -> cpsEnabled;
            case "Ping" -> pingEnabled;
            case "Armor" -> armorEnabled;
            case "Potions" -> potionsEnabled;
            case "Totems" -> totemsEnabled;
            default -> false;
        };
    }
}
