package com.cart3r.nova;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class NovaMenuScreen extends Screen {
    private static final int NAVY = 0xF0091428;
    private static final int PANEL = 0xF010203A;
    private static final int ACCENT = 0xFF3978D8;
    private static final int MUTED = 0xFF9DB3D1;
    private int page;
    private boolean waitingForFreeLookKey;

    public NovaMenuScreen() {
        super(Component.literal("NOVA Client"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(500, this.width - 24);
        int panelHeight = Math.min(316, this.height - 24);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int inner = panelWidth - 28;

        int navY = top + 54;
        int navGap = 6;
        int navWidth = (inner - navGap * 2) / 3;
        addTab("MODULES", 0, left + 14, navY, navWidth);
        addTab("PERFORMANCE", 1, left + 14 + navWidth + navGap, navY, navWidth);
        addTab("HUD EDITOR", 2, left + 14 + (navWidth + navGap) * 2, navY, navWidth);

        int contentY = top + 140;
        if (page == 0) {
            int gap = 7;
            int colWidth = (inner - gap * 2) / 3;
            String[] modules = {"FPS", "Clock", "Keystrokes", "CPS", "Ping", "Armor", "Potions", "Totems", "Crystal Optimizer", "No Animations", "Free Look"};
            for (int i = 0; i < modules.length; i++) {
                int col = i % 3;
                int row = i / 3;
                addModuleButton(modules[i], left + 14 + col * (colWidth + gap), contentY + row * 36, colWidth);
            }
            addRenderableWidget(Button.builder(freeLookKeyLabel(), button -> {
                waitingForFreeLookKey = true;
                button.setMessage(Component.literal("PRESS A KEY...  [ESC CANCELS]"));
            }).bounds(left + 14 + 2 * (colWidth + gap), contentY + 3 * 36, colWidth, 26).build());
        } else if (page == 1) {
            addRenderableWidget(Button.builder(performanceLabel("FPS BOOST"), button -> {
                NovaClient.toggleFpsBoost(minecraft);
                rebuildWidgets();
            }).bounds(left + 14, contentY + 4, inner, 26).build());
            addRenderableWidget(Button.builder(performanceLabel("RECORDING MODE"), button -> {
                NovaClient.toggleRecordingMode(minecraft);
                rebuildWidgets();
            }).bounds(left + 14, contentY + 38, inner, 26).build());
        } else {
            addRenderableWidget(Button.builder(Component.literal("OPEN EDIT HUD"), button ->
                    minecraft.setScreen(new NovaEditHudScreen()))
                    .bounds(left + 14, contentY + 4, inner, 28).build());
        }

        addRenderableWidget(Button.builder(Component.literal("CLOSE  [C]"), button -> onClose())
                .bounds(left + 14, top + panelHeight - 34, inner, 20).build());
    }

    private void addTab(String name, int targetPage, int x, int y, int width) {
        Component label = Component.literal((page == targetPage ? "◆ " : "") + name);
        addRenderableWidget(Button.builder(label, button -> {
            page = targetPage;
            rebuildWidgets();
        }).bounds(x, y, width, 22).build());
    }

    private void addModuleButton(String module, int x, int y, int width) {
        addRenderableWidget(Button.builder(moduleLabel(module), button -> {
            NovaClient.toggle(module);
            button.setMessage(moduleLabel(module));
        }).bounds(x, y, width, 26).build());
    }

    private Component freeLookKeyLabel() {
        return Component.literal("FREE LOOK KEY: " + keyName(NovaClient.freeLookKey));
    }

    private String keyName(int key) {
        String name = GLFW.glfwGetKeyName(key, 0);
        if (name != null) return name.toUpperCase();
        return key == GLFW.GLFW_KEY_SPACE ? "SPACE" : "KEY " + key;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForFreeLookKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                waitingForFreeLookKey = false;
                rebuildWidgets();
                return true;
            }
            NovaClient.freeLookKey = keyCode;
            waitingForFreeLookKey = false;
            rebuildWidgets();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private Component moduleLabel(String module) {
        return Component.literal(module + "     " + (NovaClient.enabled(module) ? "ON" : "OFF"));
    }

    private Component fpsBoostLabel() {
        return Component.literal("FPS BOOST  " +
                (NovaClient.performanceMode == NovaClient.PerformanceMode.BOOST ? "ON" : "OFF"));
    }

    private Component performanceLabel(String name) {
        boolean active = name.equals("FPS BOOST")
                ? NovaClient.performanceMode == NovaClient.PerformanceMode.BOOST
                : NovaClient.performanceMode == NovaClient.PerformanceMode.RECORDING;
        return Component.literal(name + "     " + (active ? "ON" : "OFF"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, this.width, this.height, 0xB000050D);

        int panelWidth = Math.min(500, this.width - 24);
        int panelHeight = Math.min(316, this.height - 24);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, NAVY);
        graphics.fill(left, top, left + panelWidth, top + 3, ACCENT);
        graphics.fill(left, top, left + 1, top + panelHeight, ACCENT);
        graphics.fill(left + panelWidth - 1, top, left + panelWidth, top + panelHeight, ACCENT);
        graphics.fill(left + 1, top + 83, left + panelWidth - 1, top + 84, 0xFF233B5D);

        graphics.drawString(this.font, "NOVA", left + 14, top + 13, 0xFF83B7FF, true);
        graphics.drawString(this.font, "CLIENT", left + 56, top + 13, 0xFFFFFFFF, true);
        graphics.drawString(this.font, "CLIENT CONTROL CENTER  /  PRESS C TO CLOSE", left + 14, top + 31, MUTED, false);

        if (page == 0) {
            graphics.drawString(this.font, "HUD MODULES", left + 14, top + 88, 0xFFE6F0FF, true);
            graphics.drawString(this.font, "Toggle the overlays you want displayed in-game.", left + 14, top + 101, MUTED, false);
        } else if (page == 1) {
            graphics.drawString(this.font, "PERFORMANCE PROFILES", left + 14, top + 88, 0xFFE6F0FF, true);
            String mode = switch (NovaClient.performanceMode) {
                case OFF -> "OFF  /  VANILLA SETTINGS";
                case BOOST -> "FPS BOOST ACTIVE";
                case RECORDING -> "RECORDING MODE ACTIVE";
            };
            graphics.drawString(this.font, "CURRENT: " + mode, left + 14, top + 102,
                    NovaClient.performanceMode == NovaClient.PerformanceMode.OFF ? MUTED : 0xFF79B5FF, false);
            graphics.drawString(this.font, "Profiles lower visual workload; results depend on your device.", left + 14, top + 119, MUTED, false);
        } else {
            graphics.drawString(this.font, "EDIT HUD", left + 14, top + 88, 0xFFE6F0FF, true);
            graphics.drawString(this.font, "Move enabled overlays and resize each module independently.", left + 14, top + 102, MUTED, false);
            graphics.drawString(this.font, "Drag a module to move it; use its corner handle to resize.", left + 14, top + 116, MUTED, false);
        }

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
