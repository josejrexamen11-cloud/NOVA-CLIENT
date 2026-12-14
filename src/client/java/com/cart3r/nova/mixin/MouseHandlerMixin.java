package com.cart3r.nova.mixin;

import com.cart3r.nova.NovaClient;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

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
}
