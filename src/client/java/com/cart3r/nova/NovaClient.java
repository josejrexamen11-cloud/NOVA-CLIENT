package com.cart3r.nova;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.CloudStatus;
import net.minecraft.server.level.ParticleStatus;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Map;

public final class NovaClient implements ClientModInitializer {
    public static final String MOD_ID = "rusty-client";
    public static boolean fpsEnabled = false;
    public static boolean clockEnabled = false;
    public static boolean keysEnabled = true;
    public static boolean cpsEnabled = false;
    public static boolean pingEnabled = false;
    public static boolean armorEnabled = false;
    public static boolean potionsEnabled = false;
    public static boolean totemsEnabled = false;
    public static boolean crystalOptimizerEnabled = false;
    public static boolean noAnimationsEnabled = false;
    public static boolean freeLookEnabled = false;
    public static boolean stretchScreenEnabled = false;
    public static float freeLookYaw;
    public static float freeLookPitch;
    public static int freeLookKey = GLFW.GLFW_KEY_V;
    private static boolean freeLookKeyWasDown;
    private static final Map<OptionInstance<?>, Object> savedAnimationOptions = new IdentityHashMap<>();
    private static Double savedCrystalEntityDistance;
    private static ParticleStatus savedCrystalParticles;
    public static final String[] HUD_MODULES = {"FPS", "Clock", "Keystrokes", "CPS", "Ping", "Armor", "Potions", "Totems"};
    public static final int[] hudX = {8, 8, 8, 8, 8, 8, 8, 8};
    public static final int[] hudY = {8, 27, 48, 260, 46, 65, 110, 84};
    public static final float[] hudScale = {1f, 1f, 1f, 1f, 1f, 1f, 1f, 1f};
    public static int keystrokesX = 8;
    public static int keystrokesY = 48;
    public static int leftCps;
    public static int rightCps;

    public enum PerformanceMode { OFF, BOOST, RECORDING }
    public static PerformanceMode performanceMode = PerformanceMode.OFF;
    private static final Map<OptionInstance<?>, Object> savedOptions = new IdentityHashMap<>();

    private static boolean cWasDown;
    private static boolean rightShiftWasDown;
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

            // C opens the module menu; Right Shift opens the HUD editor.
            if (down && !cWasDown) {
                if (client.screen == null) client.setScreen(new NovaMenuScreen());
                else if (client.screen instanceof NovaMenuScreen) client.setScreen(null);
            }
            cWasDown = down;
            boolean editDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (editDown && !rightShiftWasDown) {
                if (client.screen == null) client.setScreen(new NovaEditHudScreen());
                else if (client.screen instanceof NovaEditHudScreen) client.setScreen(null);
            }
            rightShiftWasDown = editDown;

            boolean freeLookDown = GLFW.glfwGetKey(window, freeLookKey) == GLFW.GLFW_PRESS;
            if (freeLookDown && !freeLookKeyWasDown && client.screen == null) {
                toggleFreeLook(client);
            }
            freeLookKeyWasDown = freeLookDown;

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


    public static void toggleFreeLook(Minecraft client) {
        if (client == null || client.player == null) return;
        if (!freeLookEnabled) {
            freeLookYaw = client.player.getYRot();
            freeLookPitch = client.player.getXRot();
            freeLookEnabled = true;
        } else {
            freeLookEnabled = false;
        }
    }

    public static void addFreeLookRotation(double yaw, double pitch) {
        freeLookYaw += (float) yaw;
        freeLookPitch = Math.max(-90.0f, Math.min(90.0f, freeLookPitch + (float) pitch));
    }

    public static void toggleCrystalOptimizer(Minecraft client) {
        if (client == null) return;
        if (!crystalOptimizerEnabled) {
            savedCrystalEntityDistance = client.options.entityDistanceScaling().get();
            savedCrystalParticles = client.options.particles().get();
            client.options.entityDistanceScaling().set(Math.min(savedCrystalEntityDistance, 0.5));
            client.options.particles().set(ParticleStatus.MINIMAL);
            crystalOptimizerEnabled = true;
        } else {
            if (savedCrystalEntityDistance != null) client.options.entityDistanceScaling().set(savedCrystalEntityDistance);
            if (savedCrystalParticles != null) client.options.particles().set(savedCrystalParticles);
            savedCrystalEntityDistance = null;
            savedCrystalParticles = null;
            crystalOptimizerEnabled = false;
        }
    }


    public static void toggleNoAnimations(Minecraft client) {
        if (client == null) return;
        if (!noAnimationsEnabled) {
            savedAnimationOptions.clear();
            saveAnimationOption(client.options.particles());
            saveAnimationOption(client.options.weatherRadius());
            saveAnimationOption(client.options.chunkSectionFadeInTime());
            saveAnimationOption(client.options.screenEffectScale());
            saveAnimationOption(client.options.fovEffectScale());
            saveAnimationOption(client.options.darknessEffectScale());
            saveAnimationOption(client.options.glintSpeed());
            saveAnimationOption(client.options.damageTiltStrength());
            saveAnimationOption(client.options.hideLightningFlash());
            client.options.particles().set(ParticleStatus.MINIMAL);
            client.options.weatherRadius().set(0);
            client.options.chunkSectionFadeInTime().set(0.0);
            client.options.screenEffectScale().set(0.0);
            client.options.fovEffectScale().set(0.0);
            client.options.darknessEffectScale().set(0.0);
            client.options.glintSpeed().set(0.0);
            client.options.damageTiltStrength().set(0.0);
            client.options.hideLightningFlash().set(true);
            noAnimationsEnabled = true;
        } else {
            restoreAnimationOption(client.options.particles());
            restoreAnimationOption(client.options.weatherRadius());
            restoreAnimationOption(client.options.chunkSectionFadeInTime());
            restoreAnimationOption(client.options.screenEffectScale());
            restoreAnimationOption(client.options.fovEffectScale());
            restoreAnimationOption(client.options.darknessEffectScale());
            restoreAnimationOption(client.options.glintSpeed());
            restoreAnimationOption(client.options.damageTiltStrength());
            restoreAnimationOption(client.options.hideLightningFlash());
            savedAnimationOptions.clear();
            noAnimationsEnabled = false;
        }
    }

    private static <T> void saveAnimationOption(OptionInstance<T> option) {
        savedAnimationOptions.put(option, option.get());
    }

    @SuppressWarnings("unchecked")
    private static <T> void restoreAnimationOption(OptionInstance<T> option) {
        Object value = savedAnimationOptions.get(option);
        if (value != null) option.set((T) value);
    }

    public static void toggleFpsBoost(Minecraft client) {
        setPerformanceMode(client, performanceMode == PerformanceMode.BOOST
                ? PerformanceMode.OFF : PerformanceMode.BOOST);
    }

    public static void toggleRecordingMode(Minecraft client) {
        setPerformanceMode(client, performanceMode == PerformanceMode.RECORDING
                ? PerformanceMode.OFF : PerformanceMode.RECORDING);
    }

    private static void setPerformanceMode(Minecraft client, PerformanceMode mode) {
        if (client == null) return;
        if (mode == PerformanceMode.OFF) {
            if (performanceMode != PerformanceMode.OFF) restorePerformanceOptions(client);
            performanceMode = PerformanceMode.OFF;
            return;
        }

        if (performanceMode == PerformanceMode.OFF) savePerformanceOptions(client.options);
        performanceMode = mode;
        applyPerformanceOptions(client, mode == PerformanceMode.RECORDING);
    }

    private static <T> void saveOption(OptionInstance<T> option) {
        savedOptions.put(option, option.get());
    }

    private static void savePerformanceOptions(net.minecraft.client.Options options) {
        savedOptions.clear();
        saveOption(options.graphicsPreset());
        saveOption(options.renderDistance());
        saveOption(options.simulationDistance());
        saveOption(options.entityDistanceScaling());
        saveOption(options.cloudStatus());
        saveOption(options.ambientOcclusion());
        saveOption(options.entityShadows());
        saveOption(options.biomeBlendRadius());
        saveOption(options.mipmapLevels());
        saveOption(options.vignette());
        saveOption(options.improvedTransparency());
        saveOption(options.weatherRadius());
        saveOption(options.cutoutLeaves());
        saveOption(options.enableVsync());
        saveOption(options.particles());
        saveOption(options.chunkSectionFadeInTime());
        saveOption(options.screenEffectScale());
        saveOption(options.fovEffectScale());
        saveOption(options.darknessEffectScale());
        saveOption(options.glintSpeed());
        saveOption(options.damageTiltStrength());
        saveOption(options.hideLightningFlash());
    }

    private static void applyPerformanceOptions(Minecraft client, boolean recording) {
        net.minecraft.client.Options options = client.options;
        options.applyGraphicsPreset(GraphicsPreset.FAST);
        options.cloudStatus().set(CloudStatus.OFF);
        options.ambientOcclusion().set(false);
        options.entityShadows().set(false);
        options.biomeBlendRadius().set(0);
        options.vignette().set(false);
        options.improvedTransparency().set(false);
        options.cutoutLeaves().set(false);

        // Strip expensive visual motion while FPS Boost is active.
        options.particles().set(ParticleStatus.MINIMAL);
        options.chunkSectionFadeInTime().set(0.0);
        options.screenEffectScale().set(0.0);
        options.fovEffectScale().set(0.0);
        options.darknessEffectScale().set(0.0);
        options.glintSpeed().set(0.0);
        options.damageTiltStrength().set(0.0);
        options.hideLightningFlash().set(true);

        if (recording) {
            // Recording profile prioritizes steadier frame delivery and lower GPU load.
            options.renderDistance().set(6);
            options.simulationDistance().set(5);
            options.entityDistanceScaling().set(0.5);
            options.weatherRadius().set(3);
            options.mipmapLevels().set(0);
            options.enableVsync().set(false);
        } else {
            // General profile keeps more world detail while reducing expensive effects.
            options.renderDistance().set(8);
            options.simulationDistance().set(5);
            options.entityDistanceScaling().set(0.75);
            options.weatherRadius().set(5);
            options.mipmapLevels().set(2);
            options.enableVsync().set(false);
        }
    }

    private static void restorePerformanceOptions(Minecraft client) {
        net.minecraft.client.Options options = client.options;
        Object preset = savedOptions.get(options.graphicsPreset());
        if (preset instanceof GraphicsPreset graphicsPreset) {
            options.applyGraphicsPreset(graphicsPreset);
        }
        restoreOption(options.renderDistance());
        restoreOption(options.simulationDistance());
        restoreOption(options.entityDistanceScaling());
        restoreOption(options.cloudStatus());
        restoreOption(options.ambientOcclusion());
        restoreOption(options.entityShadows());
        restoreOption(options.biomeBlendRadius());
        restoreOption(options.mipmapLevels());
        restoreOption(options.vignette());
        restoreOption(options.improvedTransparency());
        restoreOption(options.weatherRadius());
        restoreOption(options.cutoutLeaves());
        restoreOption(options.enableVsync());
        restoreOption(options.particles());
        restoreOption(options.chunkSectionFadeInTime());
        restoreOption(options.screenEffectScale());
        restoreOption(options.fovEffectScale());
        restoreOption(options.darknessEffectScale());
        restoreOption(options.glintSpeed());
        restoreOption(options.damageTiltStrength());
        restoreOption(options.hideLightningFlash());
        savedOptions.clear();
    }

    @SuppressWarnings("unchecked")
    private static <T> void restoreOption(OptionInstance<T> option) {
        Object value = savedOptions.get(option);
        if (value != null) option.set((T) value);
    }

    private static void trimClicks(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.removeFirst();
    }

    public static boolean handleHudClick(double mouseX, double mouseY, int button) {
        Minecraft mc = Minecraft.getInstance();
        if (button != 0 || mc == null || mc.player == null || mc.screen != null || mc.options.hideGui) return false;
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        int panelW = 280, panelH = 230;
        int left = (w - panelW) / 2;
        int top = (h - panelH) / 2;
        if (mouseX >= left - 42 && mouseX <= left - 6 && mouseY >= top + 150 && mouseY <= top + 186) {
            mc.setScreen(new NovaEditHudScreen());
            return true;
        } else if (mouseX >= left + 3 && mouseX <= left + 133 && mouseY >= top + 50 && mouseY <= top + 86) {
            mc.setScreen(new NovaMenuScreen());
            return true;
        } else if (mouseX >= left + 137 && mouseX <= left + 173 && mouseY >= top + 50 && mouseY <= top + 86) {
            mc.setScreen(new NovaMenuScreen());
            return true;
        }
        return false;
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
            case "Crystal Optimizer" -> toggleCrystalOptimizer(Minecraft.getInstance());
            case "No Animations" -> toggleNoAnimations(Minecraft.getInstance());
            case "Free Look" -> toggleFreeLook(Minecraft.getInstance());
            case "Stretch Screen" -> stretchScreenEnabled = !stretchScreenEnabled;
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
            case "Crystal Optimizer" -> crystalOptimizerEnabled;
            case "No Animations" -> noAnimationsEnabled;
            case "Free Look" -> freeLookEnabled;
            case "Stretch Screen" -> stretchScreenEnabled;
            default -> false;
        };
    }
}
