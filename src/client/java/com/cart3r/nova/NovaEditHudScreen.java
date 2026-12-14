package com.cart3r.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class NovaEditHudScreen extends Screen {
    private int selected = -1;
    private boolean resizing;
    private int offsetX, offsetY;

    public NovaEditHudScreen() { super(Component.literal("NOVA Edit HUD")); }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(width / 2 - 50, height - 28, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99030812);
        g.drawCenteredString(font, "EDIT HUD", width / 2, 10, 0xFF83B7FF);
        g.drawCenteredString(font, "Drag modules to move | Drag blue corner to resize", width / 2, 23, 0xFFFFFFFF);
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < NovaClient.HUD_MODULES.length; i++) {
            String module = NovaClient.HUD_MODULES[i];
            if (!NovaClient.enabled(module)) continue;
            int x = NovaClient.hudX[i], y = NovaClient.hudY[i];
            float scale = NovaClient.hudScale[i];
            int w = Math.max(24, (int)(NovaHud.moduleWidth(module, mc) * scale));
            int h = Math.max(18, (int)(NovaHud.moduleHeight(module, mc) * scale));
            NovaHud.drawModule(g, mc, module, x, y, scale);
            g.fill(x - 2, y - 2, x + w + 2, y, 0xFF3978D8);
            g.fill(x - 2, y + h, x + w + 2, y + h + 2, 0xFF3978D8);
            g.fill(x - 2, y, x, y + h, 0xFF3978D8);
            g.fill(x + w, y, x + w + 2, y + h, 0xFF3978D8);
            g.fill(x + w - 7, y + h - 7, x + w + 3, y + h + 3, 0xFF69A9FF);
            g.drawString(font, module, x, Math.max(35, y - 12), 0xFFB7C8E2, true);
        }
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            int mx = (int)event.x(), my = (int)event.y();
            Minecraft mc = Minecraft.getInstance();
            for (int i = NovaClient.HUD_MODULES.length - 1; i >= 0; i--) {
                String module = NovaClient.HUD_MODULES[i];
                if (!NovaClient.enabled(module)) continue;
                int x = NovaClient.hudX[i], y = NovaClient.hudY[i];
                float scale = NovaClient.hudScale[i];
                int w = Math.max(24, (int)(NovaHud.moduleWidth(module, mc) * scale));
                int h = Math.max(18, (int)(NovaHud.moduleHeight(module, mc) * scale));
                if (mx >= x + w - 12 && mx <= x + w + 5 && my >= y + h - 12 && my <= y + h + 5) {
                    selected = i; resizing = true; return true;
                }
                if (mx >= x - 3 && mx <= x + w + 3 && my >= y - 3 && my <= y + h + 3) {
                    selected = i; resizing = false; offsetX = mx - x; offsetY = my - y; return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (selected >= 0 && event.button() == 0) {
            int i = selected;
            if (resizing) {
                int baseW = Math.max(24, NovaHud.moduleWidth(NovaClient.HUD_MODULES[i], Minecraft.getInstance()));
                float scale = ((float)((int)event.x() - NovaClient.hudX[i])) / baseW;
                NovaClient.hudScale[i] = Math.max(0.5f, Math.min(2.5f, scale));
            } else {
                NovaClient.hudX[i] = Math.max(0, Math.min(width - 20, (int)event.x() - offsetX));
                NovaClient.hudY[i] = Math.max(35, Math.min(height - 45, (int)event.y() - offsetY));
            }
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0) { selected = -1; resizing = false; }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() { if (minecraft != null) minecraft.setScreen(new NovaMenuScreen()); }
    @Override
    public boolean isPauseScreen() { return false; }
}