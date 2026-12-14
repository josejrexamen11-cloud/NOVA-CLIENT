package com.cart3r.nova.mixin;

import com.cart3r.nova.NovaClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float nova$useFreeLookYaw(float yaw) {
        return NovaClient.freeLookEnabled ? NovaClient.freeLookYaw : yaw;
    }

    @ModifyVariable(method = "setRotation(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float nova$useFreeLookPitch(float pitch) {
        return NovaClient.freeLookEnabled ? NovaClient.freeLookPitch : pitch;
    }
}
