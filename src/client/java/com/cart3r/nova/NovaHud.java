package com.cart3r.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class NovaHud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private NovaHud() {}

    public static void render(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker deltaTracker) {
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
            y += 19;
        }
        if (NovaClient.keysEnabled) {
            boolean w = mc.options.keyUp.isDown();
            boolean a = mc.options.keyLeft.isDown();
            boolean s = mc.options.keyDown.isDown();
            boolean d = mc.options.keyRight.isDown();
            String keys = (w ? "[W]" : " W ") + "  " + (a ? "[A]" : " A ") + (s ? "[S]" : " S ") + (d ? "[D]" : " D ");
            drawPanel(graphics, mc, "KEYS  " + keys, x, y);
        }
    }

    private static void drawPanel(GuiGraphicsExtractor graphics, Minecraft mc, String text, int x, int y) {
        int width = mc.font.width(text) + 12;
        graphics.fill(x, y, x + width, y + 15, 0xC9101B31);
        graphics.fill(x, y, x + 2, y + 15, 0xFF3978D8);
        graphics.text(mc.font, text, x + 7, y + 4, 0xFFFFFFFF, true);
    }
}
