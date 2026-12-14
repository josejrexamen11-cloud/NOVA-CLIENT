package com.cart3r.nova;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class NovaHud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("h:mm:ss a");
    private NovaHud() {}

    public static void render(GuiGraphics g, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.screen != null) return;

        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();

        // Compact, transparent Lunar-inspired center control strip. No client logo or title.
        drawCenterControls(g, mc, width, height);

        // Screenshot-style keystrokes anchored to the lower-left corner.
        if (NovaClient.keysEnabled) {
            int key = 39, gap = 1, x = (int)(width * 0.18), y = height - 163;
            drawKey(g, mc, "W", x + key + gap, y, key, key, mc.options.keyUp.isDown());
            drawKey(g, mc, "A", x, y + key + gap, key, key, mc.options.keyLeft.isDown());
            drawKey(g, mc, "S", x + key + gap, y + key + gap, key, key, mc.options.keyDown.isDown());
            drawKey(g, mc, "D", x + (key + gap) * 2, y + key + gap, key, key, mc.options.keyRight.isDown());
            int mouseY = y + (key + gap) * 2;
            int mouseW = (key * 3 + gap * 2 - gap) / 2;
            drawMouse(g, mc, "LMB", x, mouseY, mouseW, key);
            drawMouse(g, mc, "RMB", x + mouseW + gap, mouseY, mouseW, key);
        }

        // Minimal right-edge client scoreboard; vanilla boss bar and hotbar remain untouched.
        drawScoreboard(g, mc, width);

        for (int i = 0; i < NovaClient.HUD_MODULES.length; i++) {
            String module = NovaClient.HUD_MODULES[i];
            if (module.equals("Keystrokes") || !NovaClient.enabled(module)) continue;
            drawModule(g, mc, module, NovaClient.hudX[i], NovaClient.hudY[i], NovaClient.hudScale[i]);
        }
    }

    private static void drawCenterControls(GuiGraphics g, Minecraft mc, int width, int height) {
        int panelW = 280, panelH = 230;
        int x = (width - panelW) / 2;
        int y = (height - panelH) / 2;

        // Thin purple outline and very light glass tint, preserving gameplay visibility.
        g.fill(x, y, x + panelW, y + 1, 0x806D668E);
        g.fill(x, y + panelH - 1, x + panelW, y + panelH, 0x806D668E);
        g.fill(x, y, x + 1, y + panelH, 0x806D668E);
        g.fill(x + panelW - 1, y, x + panelW, y + panelH, 0x806D668E);
        g.fill(x + 1, y + 1, x + panelW - 1, y + panelH - 1, 0x10000000);

        // Left: edit-HUD shortcut.
        drawButton(g, mc, "HUD", x - 42, y + 150, 36, 36);
        // Center: the only labeled primary button.
        drawButton(g, mc, "MODS", x + 3, y + 150, 130, 36);
        // Right: cosmetics shortcut.
        drawButton(g, mc, "◇", x + 137, y + 150, 36, 36);
        g.fill(x + 166, y + 148, x + 171, y + 153, 0xFF36C78A);
    }

    private static void drawButton(GuiGraphics g, Minecraft mc, String label, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0x4A202020);
        g.fill(x, y, x + w, y + 1, 0x805F6680);
        g.fill(x, y + h - 1, x + w, y + h, 0x805F6680);
        g.fill(x, y, x + 1, y + h, 0x805F6680);
        g.fill(x + w - 1, y, x + w, y + h, 0x805F6680);
        g.drawCenteredString(mc.font, label, x + w / 2, y + (h - 9) / 2, 0xFFE5E5E5);
    }

    private static void drawScoreboard(GuiGraphics g, Minecraft mc, int width) {
        int x = width - 116;
        int y = Math.max(8, mc.getWindow().getGuiScaledHeight() / 2 - 24);
        g.fill(x - 4, y - 3, width, y + 47, 0x55000000);
        g.drawString(mc.font, "Client", x, y, 0xFFFFFFFF, true);
        g.drawString(mc.font, "FPS", x, y + 13, 0xFFFFFFFF, true);
        String fps = Integer.toString(mc.getFps());
        g.drawString(mc.font, fps, width - mc.font.width(fps) - 4, y + 13, 0xFFFF5555, true);
        int ping = -1;
        if (mc.getConnection() != null && mc.player != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = info.getLatency();
        }
        g.drawString(mc.font, "Ping", x, y + 26, 0xFFFFFFFF, true);
        String pingText = ping < 0 ? "--" : ping + " ms";
        g.drawString(mc.font, pingText, width - mc.font.width(pingText) - 4, y + 26, 0xFFFF5555, true);
    }

    public static int moduleWidth(String module, Minecraft mc) {
        return switch (module) {
            case "Keystrokes" -> 116;
            case "Armor" -> 148;
            case "CPS" -> 100;
            case "FPS" -> mc.font.width("FPS  " + mc.getFps()) + 12;
            case "Clock" -> mc.font.width("TIME  12:00:00 PM") + 12;
            case "Ping" -> mc.font.width("PING  999 ms") + 12;
            case "Totems" -> mc.font.width("TOTEMS  99") + 12;
            default -> 120;
        };
    }

    public static int moduleHeight(String module, Minecraft mc) {
        return switch (module) {
            case "Keystrokes" -> 116;
            case "Armor", "CPS" -> 38;
            case "Potions" -> Math.max(19, mc.player == null ? 19 : mc.player.getActiveEffects().size() * 19);
            default -> 19;
        };
    }

    public static void drawModule(GuiGraphics graphics, Minecraft mc, String module, int x, int y, float scale) {
        graphics.pose().pushMatrix();
        graphics.pose().translate((float)x, (float)y);
        graphics.pose().scale(scale, scale);
        switch (module) {
            case "FPS" -> drawPanel(graphics, mc, "FPS  " + mc.getFps(), 0, 0);
            case "Clock" -> drawPanel(graphics, mc, "TIME  " + LocalTime.now().format(CLOCK), 0, 0);
            case "Ping" -> {
                int ping = -1;
                if (mc.getConnection() != null && mc.player != null) {
                    var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                    if (info != null) ping = info.getLatency();
                }
                drawPanel(graphics, mc, "PING  " + (ping < 0 ? "--" : ping + " ms"), 0, 0);
            }
            case "Totems" -> {
                int count = 0;
                if (mc.player != null) for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                    ItemStack stack = mc.player.getInventory().getItem(i);
                    if (stack.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)) count += stack.getCount();
                }
                drawPanel(graphics, mc, "TOTEMS  " + count, 0, 0);
            }
            case "Armor" -> drawArmor(graphics, mc, 0, 0);
            case "Potions" -> {
                int yy = 0;
                if (mc.player != null) for (MobEffectInstance effect : mc.player.getActiveEffects()) {
                    String name = effect.getEffect().value().getDisplayName().getString();
                    int seconds = Math.max(0, effect.getDuration() / 20);
                    String duration = String.format("%d:%02d", seconds / 60, seconds % 60);
                    String level = effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "";
                    drawPanel(graphics, mc, name + level + "  " + duration, 0, yy);
                    yy += 19;
                }
            }
            case "CPS" -> {
                drawPanel(graphics, mc, "LMB  " + NovaClient.leftCps + " CPS", 0, 0);
                drawPanel(graphics, mc, "RMB  " + NovaClient.rightCps + " CPS", 0, 19);
            }
        }
        graphics.pose().popMatrix();
    }

    private static void drawArmor(GuiGraphics g, Minecraft mc, int x, int y) {
        int slot = 0;
        ItemStack[] armor = {
                mc.player.getItemBySlot(EquipmentSlot.HEAD),
                mc.player.getItemBySlot(EquipmentSlot.CHEST),
                mc.player.getItemBySlot(EquipmentSlot.LEGS),
                mc.player.getItemBySlot(EquipmentSlot.FEET)
        };
        for (ItemStack stack : armor) {
            int drawX = x + slot * 38;
            if (!stack.isEmpty()) {
                g.renderItem(stack, drawX + 9, y + 2);
                if (stack.isDamageableItem()) {
                    int remaining = Math.max(0, 100 - (int)(100.0 * stack.getDamageValue() / stack.getMaxDamage()));
                    g.drawCenteredString(mc.font, remaining + "%", drawX + 17, y + 22,
                            remaining <= 20 ? 0xFFFF5555 : 0xFFFFFFFF);
                }
            } else g.drawCenteredString(mc.font, "-", drawX + 17, y + 12, 0xFF8996AA);
            slot++;
        }
    }

    private static void drawKey(GuiGraphics g, Minecraft mc, String label, int x, int y,
                                int w, int h, boolean pressed) {
        int fill = pressed ? 0xAA496A4B : 0x66303030;
        g.fill(x, y, x + w, y + h, fill);
        g.fill(x, y, x + w, y + 1, 0x57FFFFFF);
        g.drawCenteredString(mc.font, label, x + w / 2, y + (h - 9) / 2, 0xFFFFFFFF);
    }

    private static void drawMouse(GuiGraphics g, Minecraft mc, String label, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0x66303030);
        g.drawCenteredString(mc.font, label, x + w / 2, y + (h - 9) / 2, 0xFFFFFFFF);
    }

    private static void drawPanel(GuiGraphics g, Minecraft mc, String text, int x, int y) {
        g.drawString(mc.font, text, x, y + 4, 0xFFFFFFFF, true);
    }
}
