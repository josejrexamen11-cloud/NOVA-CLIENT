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

    public static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;
        for (int i = 0; i < NovaClient.HUD_MODULES.length; i++) {
            String module = NovaClient.HUD_MODULES[i];
            if (NovaClient.enabled(module)) drawModule(graphics, mc, module, NovaClient.hudX[i], NovaClient.hudY[i], NovaClient.hudScale[i]);
        }
    }

    public static int moduleWidth(String module, Minecraft mc) {
        return switch (module) {
            case "Keystrokes", "Armor" -> 148;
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
            case "Keystrokes" -> 225;
            case "Armor", "CPS" -> 38;
            case "Potions" -> Math.max(19, mc.player == null ? 19 : mc.player.getActiveEffects().size() * 19);
            default -> 19;
        };
    }

    public static void drawModule(GuiGraphics g, Minecraft mc, String module, int x, int y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate((float)x, (float)y);
        g.pose().scale(scale, scale);
        switch (module) {
            case "FPS" -> drawPanel(g, mc, "FPS  " + mc.getFps(), 0, 0);
            case "Clock" -> drawPanel(g, mc, "TIME  " + LocalTime.now().format(CLOCK), 0, 0);
            case "Ping" -> {
                int ping = -1;
                if (mc.getConnection() != null && mc.player != null) {
                    var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                    if (info != null) ping = info.getLatency();
                }
                drawPanel(g, mc, "PING  " + (ping < 0 ? "--" : ping + " ms"), 0, 0);
            }
            case "Totems" -> {
                int count = 0;
                if (mc.player != null) for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                    ItemStack stack = mc.player.getInventory().getItem(i);
                    if (stack.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)) count += stack.getCount();
                }
                drawPanel(g, mc, "TOTEMS  " + count, 0, 0);
            }
            case "Armor" -> drawArmor(g, mc, 0, 0);
            case "Potions" -> {
                int yy = 0;
                if (mc.player != null) for (MobEffectInstance effect : mc.player.getActiveEffects()) {
                    String name = effect.getEffect().value().getDisplayName().getString();
                    int seconds = Math.max(0, effect.getDuration() / 20);
                    String duration = String.format("%d:%02d", seconds / 60, seconds % 60);
                    String level = effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "";
                    drawPanel(g, mc, name + level + "  " + duration, 0, yy);
                    yy += 19;
                }
            }
            case "Keystrokes" -> drawKeystrokes(g, mc, 0, 0);
            case "CPS" -> {
                drawPanel(g, mc, "LMB  " + NovaClient.leftCps + " CPS", 0, 0);
                drawPanel(g, mc, "RMB  " + NovaClient.rightCps + " CPS", 0, 19);
            }
        }
        g.pose().popMatrix();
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
            g.fill(drawX, y, drawX + 34, y + 34, 0xC9101B31);
            if (!stack.isEmpty()) {
                g.renderItem(stack, drawX + 9, y + 2);
                if (stack.isDamageableItem()) {
                    int remaining = Math.max(0, 100 - (int) (100.0 * stack.getDamageValue() / stack.getMaxDamage()));
                    String text = remaining + "%";
                    g.drawCenteredString(mc.font, text, drawX + 17, y + 22, remaining <= 20 ? 0xFFFF5555 : 0xFFFFFFFF);
                }
            } else {
                g.drawCenteredString(mc.font, "-", drawX + 17, y + 12, 0xFF8996AA);
            }
            slot++;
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
        drawMouse(g, mc, "LMB", NovaClient.leftCps + " CPS", x, mouseY, mouseWidth, 62);
        drawMouse(g, mc, "RMB", NovaClient.rightCps + " CPS", x + mouseWidth + gap, mouseY, mouseWidth, 62);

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
