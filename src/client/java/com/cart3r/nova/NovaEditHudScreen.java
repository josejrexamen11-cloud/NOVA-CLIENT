package com.cart3r.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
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
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        if (event.button() == 0 && mouseX >= NovaClient.keystrokesX && mouseX <= NovaClient.keystrokesX + 148
                && mouseY >= NovaClient.keystrokesY && mouseY <= NovaClient.keystrokesY + 225) {
            dragging = true;
            dragOffsetX = (int) mouseX - NovaClient.keystrokesX;
            dragOffsetY = (int) mouseY - NovaClient.keystrokesY;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging && event.button() == 0) {
            NovaClient.keystrokesX = Math.max(0, Math.min(width - 148, (int) event.x() - dragOffsetX));
            NovaClient.keystrokesY = Math.max(0, Math.min(height - 225, (int) event.y() - dragOffsetY));
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0) dragging = false;
        return super.mouseReleased(event);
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
