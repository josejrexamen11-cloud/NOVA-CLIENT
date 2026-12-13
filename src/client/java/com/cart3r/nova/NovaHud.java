package com.cart3r.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class NovaHud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("h:mm:ss a");
    private NovaHud() {}

    public static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;
        int x = 8;
        int y = 8;
        if (NovaClient.fpsEnabled) {
            drawPanel(graphics, mc, "FPS  " + mc.getFps(), x, y);
            y += 19;
        }
        if (NovaClient.clockEnabled) {
            drawPanel(graphics, mc, "TIME  " + LocalTime.now().format(CLOCK), x, y);
        }
        if (NovaClient.keysEnabled) {
            drawKeystrokes(graphics, mc, NovaClient.keystrokesX, NovaClient.keystrokesY);
        }
    }

    public static void drawKeystrokes(GuiGraphics g, Minecraft mc, int x, int y) {
        int key = 46;
        int gap = 5;
        int width = key * 3 + gap * 2;
        int centerX = x + (width - key) / 2;

        drawKey(g, mc, "W", centerX, y, key, key, mc.options.keyUp.isDown());
        drawKey(g, mc, "A", x, y + key + gap, key, key, mc.options.keyLeft.isDown());
        drawKey(g, mc, "S", x + key + gap, y + key + gap, key, key, mc.options.keyDown.isDown());
        drawKey(g, mc, "D", x + (key + gap) * 2, y + key + gap, key, key, mc.options.keyRight.isDown());

        int mouseY = y + (key + gap) * 2;
        int mouseWidth = (width - gap) / 2;
        drawMouse(g, mc, "LMB", "0 CPS", x, mouseY, mouseWidth, 62);
        drawMouse(g, mc, "RMB", "0 CPS", x + mouseWidth + gap, mouseY, mouseWidth, 62);

        int spaceY = mouseY + 62 + gap;
        g.fill(x, spaceY, x + width, spaceY + 56, 0xB85C5C5C);
        g.drawString(mc.font, "________________", x + (width - mc.font.width("________________")) / 2,
                spaceY + 22, 0xFFFFFFFF, true);
    }

    private static void drawKey(GuiGraphics g, Minecraft mc, String label, int x, int y,
                                int w, int h, boolean pressed) {
        g.fill(x, y, x + w, y + h, pressed ? 0xD8878787 : 0xB85C5C5C);
        int tx = x + (w - mc.font.width(label)) / 2;
        int ty = y + (h - 9) / 2;
        g.drawString(mc.font, label, tx + 3, ty + 3, 0xFF333333, false);
        g.drawString(mc.font, label, tx, ty, 0xFFFFFFFF, false);
    }

    private static void drawMouse(GuiGraphics g, Minecraft mc, String button, String cps,
                                  int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xB85C5C5C);
        int firstX = x + (w - mc.font.width(button)) / 2;
        int secondX = x + (w - mc.font.width(cps)) / 2;
        g.drawString(mc.font, button, firstX + 3, y + 12 + 3, 0xFF333333, true);
        g.drawString(mc.font, button, firstX, y + 12, 0xFFFFFFFF, true);
        g.drawString(mc.font, cps, secondX + 3, y + 36 + 3, 0xFF333333, true);
        g.drawString(mc.font, cps, secondX, y + 36, 0xFFFFFFFF, true);
    }

    private static void drawPanel(GuiGraphics graphics, Minecraft mc, String text, int x, int y) {
        int width = mc.font.width(text) + 12;
        graphics.fill(x, y, x + width, y + 15, 0xC9101B31);
        graphics.fill(x, y, x + 2, y + 15, 0xFF3978D8);
        graphics.drawString(mc.font, text, x + 7, y + 4, 0xFFFFFFFF, true);
    }
}
