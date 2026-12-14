package com.cart3r.nova.mixin;

import com.cart3r.nova.NovaClient;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.lwjgl.glfw.GLFW;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Redirect(
            method = "turnPlayer(D)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;turn(DD)V"
            )
    )
    private void nova$redirectPlayerLook(Entity entity, double yaw, double pitch) {
        if (NovaClient.freeLookEnabled && entity == net.minecraft.client.Minecraft.getInstance().player) {
            NovaClient.addFreeLookRotation(yaw, pitch);
            return;
        }
        entity.turn(yaw, pitch);
    }
    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void nova$clickHud(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS) return;
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.screen != null) return;
        double[] cursorX = new double[1];
        double[] cursorY = new double[1];
        GLFW.glfwGetCursorPos(window, cursorX, cursorY);
        double guiX = cursorX[0] * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getWidth();
        double guiY = cursorY[0] * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getHeight();
        if (NovaClient.handleHudClick(guiX, guiY, button)) ci.cancel();
    }

}
