package com.cart3r.nova;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class NovaMenuScreen extends Screen {
    private static final int BG = 0xE909111F;
    private static final int PANEL = 0xEE14243A;
    private static final int BLUE = 0xFF3978D8;
    private static final int TEXT = 0xFFF0F5FF;
    private static final int MUTED = 0xFF9AADC8;

    private enum Page { PVP, HUD, PERFORMANCE, SETTINGS }
    private Page page = Page.PVP;
    private int scroll;
    private int panelLeft, panelTop, panelWidth, panelHeight, contentLeft, contentTop, contentWidth;
    private final List<String> visibleModules = new ArrayList<>();

    public NovaMenuScreen() {
        super(Component.literal("Client Mod Menu"));
    }

    @Override
    protected void init() {
        clearWidgets();
        panelWidth = Math.min(560, this.width - 20);
        panelHeight = Math.min(340, this.height - 20);
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;
        int sideWidth = Math.min(112, panelWidth / 4);
        contentLeft = panelLeft + sideWidth + 14;
        contentTop = panelTop + 58;
        contentWidth = panelLeft + panelWidth - 16 - contentLeft;

        int navY = panelTop + 62;
        int navH = 27;
        addNav("PVP", Page.PVP, navY);
        addNav("HUD", Page.HUD, navY + 34);
        addNav("PERFORMANCE", Page.PERFORMANCE, navY + 68);
        addNav("SETTINGS", Page.SETTINGS, navY + 102);

        if (page == Page.PVP) {
            addModules(new String[]{"Free Look", "CPS", "Armor", "Potions", "Totems"});
        } else if (page == Page.HUD) {
            addModules(new String[]{"Keystrokes", "FPS", "Ping", "Clock"});
        } else if (page == Page.PERFORMANCE) {
            addModules(new String[]{"Crystal Optimizer", "No Animations", "Stretch Screen"});
            int y = contentTop + 5 * 35 - scroll * 35;
            addRenderableWidget(Button.builder(perfLabel("FPS BOOST", NovaClient.performanceMode == NovaClient.PerformanceMode.BOOST),
                    b -> { NovaClient.toggleFpsBoost(minecraft); rebuildWidgets(); })
                    .bounds(contentLeft, y, contentWidth, 27).build());
            addRenderableWidget(Button.builder(perfLabel("RECORDING MODE", NovaClient.performanceMode == NovaClient.PerformanceMode.RECORDING),
                    b -> { NovaClient.toggleRecordingMode(minecraft); rebuildWidgets(); })
                    .bounds(contentLeft, y + 34, contentWidth, 27).build());
        }

        addRenderableWidget(Button.builder(Component.literal("CLOSE  [ESC]"), b -> onClose())
                .bounds(panelLeft + panelWidth - 105, panelTop + panelHeight - 31, 91, 20).build());
    }

    private void addNav(String label, Page target, int y) {
        int x = panelLeft + 9;
        int w = Math.min(96, panelWidth / 4 - 4);
        addRenderableWidget(Button.builder(Component.literal((page == target ? "» " : "") + label), b -> {
            page = target;
            scroll = 0;
            rebuildWidgets();
        }).bounds(x, y, w, 25).build());
    }

    private void addModules(String[] modules) {
        visibleModules.clear();
        visibleModules.addAll(List.of(modules));
        int maxVisible = Math.max(1, (panelTop + panelHeight - 48 - contentTop) / 35);
        int maxScroll = Math.max(0, modules.length - maxVisible);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        for (int i = 0; i < modules.length; i++) {
            if (i < scroll || i >= scroll + maxVisible) continue;
            String module = modules[i];
            int y = contentTop + (i - scroll) * 35;
            addRenderableWidget(Button.builder(moduleLabel(module), b -> {
                NovaClient.toggle(module);
                b.setMessage(moduleLabel(module));
            }).bounds(contentLeft, y, contentWidth, 27).build());
        }
    }

    private Component moduleLabel(String module) {
        return Component.literal(module.toUpperCase() + "     " + (NovaClient.enabled(module) ? "ON" : "OFF"));
    }

    private Component perfLabel(String label, boolean active) {
        return Component.literal(label + "     " + (active ? "ON" : "OFF"));
    }

    private String keyName(int key) {
        String name = GLFW.glfwGetKeyName(key, 0);
        if (name != null) return name.toUpperCase();
        return key == GLFW.GLFW_KEY_SPACE ? "SPACE" : "KEY " + key;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseX >= contentLeft && mouseX <= panelLeft + panelWidth - 10
                && mouseY >= contentTop && mouseY < panelTop + panelHeight - 42) {
            int next = Math.max(0, scroll - (int)Math.signum(scrollY));
            if (next != scroll) {
                scroll = next;
                rebuildWidgets();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x88000000);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, BG);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 3, BLUE);
        g.fill(panelLeft, panelTop, panelLeft + 1, panelTop + panelHeight, BLUE);
        g.fill(panelLeft + panelWidth - 1, panelTop, panelLeft + panelWidth, panelTop + panelHeight, BLUE);
        g.fill(panelLeft + 1, panelTop + 44, panelLeft + panelWidth - 1, panelTop + 45, 0xFF263B59);
        g.fill(panelLeft + 1, panelTop + 45, contentLeft - 7, panelTop + panelHeight - 1, 0x99101C30);

        g.drawString(font, "CLIENT", panelLeft + 14, panelTop + 13, TEXT, true);
        g.drawString(font, "MOD MENU  /  " + page.name(), panelLeft + 82, panelTop + 13, MUTED, false);
        g.drawString(font, pageTitle(), contentLeft, panelTop + 30, TEXT, true);
        g.drawString(font, pageSubtitle(), contentLeft, panelTop + 43, MUTED, false);

        super.render(g, mouseX, mouseY, delta);
        if (page == Page.PVP || page == Page.HUD || page == Page.PERFORMANCE) {
            int maxVisible = Math.max(1, (panelTop + panelHeight - 48 - contentTop) / 35);
            if (visibleModules.size() > maxVisible) {
                g.drawString(font, "SCROLL FOR MORE", contentLeft, panelTop + panelHeight - 43, MUTED, false);
            }
        } else {
            g.drawString(font, "RIGHT SHIFT", contentLeft, contentTop + 8, TEXT, true);
            g.drawString(font, "Open or close the HUD editor.", contentLeft, contentTop + 23, MUTED, false);
            g.drawString(font, "ESC", contentLeft, contentTop + 52, TEXT, true);
            g.drawString(font, "Close the client menu.", contentLeft, contentTop + 67, MUTED, false);
            g.drawString(font, "FREE LOOK KEY", contentLeft, contentTop + 96, TEXT, true);
            g.drawString(font, keyName(NovaClient.freeLookKey), contentLeft, contentTop + 111, MUTED, false);
        }
    }

    private String pageTitle() {
        return switch (page) {
            case PVP -> "PVP MODULES";
            case HUD -> "HUD MODULES";
            case PERFORMANCE -> "PERFORMANCE";
            case SETTINGS -> "SETTINGS";
        };
    }

    private String pageSubtitle() {
        return switch (page) {
            case PVP -> "Combat information and view controls";
            case HUD -> "Toggle your on-screen overlays";
            case PERFORMANCE -> "Client-side visual performance options";
            case SETTINGS -> "Client controls and keybind information";
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
