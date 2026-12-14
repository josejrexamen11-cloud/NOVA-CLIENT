package com.cart3r.nova;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class NovaMenuScreen extends Screen {
    public NovaMenuScreen() {
        super(Component.literal("NOVA Client"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(360, this.width - 32);
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(12, (this.height - 310) / 2);
        int buttonWidth = Math.min(145, (panelWidth - 28) / 2);
        addModuleButton("FPS", left + 14, top + 58, buttonWidth);
        addModuleButton("Clock", left + 14 + buttonWidth + 8, top + 58, buttonWidth);
        addModuleButton("Keystrokes", left + 14, top + 88, buttonWidth);
        addModuleButton("CPS", left + 14 + buttonWidth + 8, top + 88, buttonWidth);
        addModuleButton("Ping", left + 14, top + 118, buttonWidth);
        addModuleButton("Armor", left + 14 + buttonWidth + 8, top + 118, buttonWidth);
        addModuleButton("Potions", left + 14, top + 148, buttonWidth);
        addModuleButton("Totems", left + 14 + buttonWidth + 8, top + 148, buttonWidth);
        addRenderableWidget(Button.builder(performanceLabel("FPS BOOST"), button -> {
            NovaClient.toggleFpsBoost(minecraft);
            button.setMessage(performanceLabel("FPS BOOST"));
        }).bounds(left + 14, top + 180, panelWidth - 28, 20).build());
        addRenderableWidget(Button.builder(performanceLabel("RECORDING MODE"), button -> {
            NovaClient.toggleRecordingMode(minecraft);
            button.setMessage(performanceLabel("RECORDING MODE"));
        }).bounds(left + 14, top + 204, panelWidth - 28, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Edit HUD"), button -> minecraft.setScreen(new NovaEditHudScreen()))
                .bounds(left + 14, top + 232, panelWidth - 28, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .bounds(left + 14, top + 258, panelWidth - 28, 20).build());
    }

    private void addModuleButton(String module, int x, int y, int width) {
        addRenderableWidget(Button.builder(label(module), button -> {
            NovaClient.toggle(module);
            button.setMessage(label(module));
        }).bounds(x, y, width, 22).build());
    }

    private Component label(String module) {
        return Component.literal(module + "  " + (NovaClient.enabled(module) ? "ON" : "OFF"));
    }

    private Component performanceLabel(String name) {
        boolean active = name.equals("FPS BOOST")
                ? NovaClient.performanceMode == NovaClient.PerformanceMode.BOOST
                : NovaClient.performanceMode == NovaClient.PerformanceMode.RECORDING;
        return Component.literal(name + "  " + (active ? "ON" : "OFF"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, this.width, this.height, 0x99030812);
        int panelWidth = Math.min(360, this.width - 32);
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(12, (this.height - 310) / 2);
        graphics.fill(left, top, left + panelWidth, top + 294, 0xF00A1428);
        graphics.fill(left, top, left + panelWidth, top + 1, 0xFF28599C);
        graphics.fill(left, top + 293, left + panelWidth, top + 252, 0xFF28599C);
        graphics.fill(left, top, left + 1, top + 252, 0xFF28599C);
        graphics.fill(left + panelWidth - 1, top, left + panelWidth, top + 252, 0xFF28599C);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFF3978D8);
        graphics.drawString(this.font, "NOVA CLIENT", left + 14, top + 16, 0xFF83B7FF, true);
        graphics.drawString(this.font, "PVP + CLIENT MODULES  /  PRESS C", left + 14, top + 36, 0xFFB7C8E2, false);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
