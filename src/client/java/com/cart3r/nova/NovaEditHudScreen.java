package com.cart3r.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class NovaEditHudScreen extends Screen {
    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public NovaEditHudScreen() {
        super(Component.literal("NOVA Edit HUD"));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(width / 2 - 50, height - 32, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x99030812);
        graphics.drawCenteredString(font, "EDIT HUD", width / 2, 14, 0xFF83B7FF);
        graphics.drawCenteredString(font, "Drag the keystrokes panel to move it", width / 2, 28, 0xFFFFFFFF);
        NovaHud.drawKeystrokes(graphics, Minecraft.getInstance(), NovaClient.keystrokesX, NovaClient.keystrokesY);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelWidth = 148;
        int panelHeight = 225;
        if (button == 0 && mouseX >= NovaClient.keystrokesX && mouseX <= NovaClient.keystrokesX + panelWidth
                && mouseY >= NovaClient.keystrokesY && mouseY <= NovaClient.keystrokesY + panelHeight) {
            dragging = true;
            dragOffsetX = (int) mouseX - NovaClient.keystrokesX;
            dragOffsetY = (int) mouseY - NovaClient.keystrokesY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0) {
            NovaClient.keystrokesX = Math.max(0, Math.min(width - 148, (int) mouseX - dragOffsetX));
            NovaClient.keystrokesY = Math.max(0, Math.min(height - 225, (int) mouseY - dragOffsetY));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreen(new NovaMenuScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
