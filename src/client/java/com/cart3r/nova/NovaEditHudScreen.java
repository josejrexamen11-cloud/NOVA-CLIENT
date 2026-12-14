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
    private int resizeStartX, resizeStartY;
    private float resizeStartScale;

    public NovaEditHudScreen() { super(Component.literal("NOVA Edit HUD")); }

    @Override
    protected void init() {
        // Compact centered module menu, kept separate from the draggable HUD elements.
        int menuWidth = Math.min(224, Math.max(176, width - 24));
        int left = (width - menuWidth) / 2;
        int top = Math.max(38, (height - 190) / 2);
        int gap = 6;
        int buttonWidth = (menuWidth - 22 - gap) / 2;
        String[] modules = NovaClient.HUD_MODULES;
        for (int i = 0; i < modules.length; i++) {
            final String module = modules[i];
            int col = i % 2;
            int row = i / 2;
            addRenderableWidget(Button.builder(moduleLabel(module), button -> {
                NovaClient.toggle(module);
                button.setMessage(moduleLabel(module));
            }).bounds(left + 8 + col * (buttonWidth + gap), top + 26 + row * 25, buttonWidth, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("MOD MENU"), button -> {
            // This screen itself is the centered mod menu while editing the HUD.
        }).bounds(left + 8, top + 2, menuWidth - 16, 20).build());
        addRenderableWidget(Button.builder(Component.literal("DONE  [C]"), button -> onClose())
                .bounds(width / 2 - 52, height - 28, 104, 20).build());
    }

    private Component moduleLabel(String module) {
        return Component.literal(module + " " + (NovaClient.enabled(module) ? "ON" : "OFF"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99030812);
        g.drawCenteredString(font, "EDIT HUD  /  PRESS C TO CLOSE", width / 2, 10, 0xFF83B7FF);
        g.drawCenteredString(font, "Drag overlays to move them; drag the blue corner to resize", width / 2, 23, 0xFFFFFFFF);
        int menuWidth = Math.min(224, Math.max(176, width - 24));
        int menuLeft = (width - menuWidth) / 2;
        int menuTop = Math.max(38, (height - 190) / 2);
        g.fill(menuLeft, menuTop, menuLeft + menuWidth, menuTop + 132, 0xE0091428);
        g.fill(menuLeft, menuTop, menuLeft + menuWidth, menuTop + 2, 0xFF3978D8);
        g.fill(menuLeft, menuTop, menuLeft + 1, menuTop + 132, 0xFF3978D8);
        g.fill(menuLeft + menuWidth - 1, menuTop, menuLeft + menuWidth, menuTop + 132, 0xFF3978D8);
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
            // Large, high-contrast resize grip at the bottom-right corner.
            g.fill(x + w - 18, y + h - 18, x + w + 4, y + h + 4, 0xFF10294A);
            g.fill(x + w - 15, y + h - 15, x + w + 1, y + h + 1, 0xFF69A9FF);
            g.fill(x + w - 12, y + h - 12, x + w - 8, y + h - 8, 0xFFFFFFFF);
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
                if (mx >= x + w - 20 && mx <= x + w + 8 && my >= y + h - 20 && my <= y + h + 8) {
                    selected = i;
                    resizing = true;
                    resizeStartX = mx;
                    resizeStartY = my;
                    resizeStartScale = scale;
                    return true;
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
                int baseH = Math.max(18, NovaHud.moduleHeight(NovaClient.HUD_MODULES[i], Minecraft.getInstance()));
                float scaleX = resizeStartScale + ((float)event.x() - resizeStartX) / baseW;
                float scaleY = resizeStartScale + ((float)event.y() - resizeStartY) / baseH;
                float scale = Math.max(scaleX, scaleY);
                NovaClient.hudScale[i] = Math.max(0.5f, Math.min(2.5f, scale));
            } else {
                Minecraft mc = Minecraft.getInstance();
                String module = NovaClient.HUD_MODULES[i];
                float scale = NovaClient.hudScale[i];
                int moduleW = Math.max(24, (int)(NovaHud.moduleWidth(module, mc) * scale));
                int moduleH = Math.max(18, (int)(NovaHud.moduleHeight(module, mc) * scale));
                // Clamp the whole overlay, not just its top-left point, so tall
                // modules can be moved right down to the bottom edge without clipping.
                int maxX = Math.max(0, width - moduleW - 4);
                int maxY = Math.max(35, height - moduleH - 4);
                NovaClient.hudX[i] = Math.max(0, Math.min(maxX, (int)event.x() - offsetX));
                NovaClient.hudY[i] = Math.max(35, Math.min(maxY, (int)event.y() - offsetY));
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
    public void onClose() { if (minecraft != null) minecraft.setScreen(null); }
    @Override
    public boolean isPauseScreen() { return false; }
}