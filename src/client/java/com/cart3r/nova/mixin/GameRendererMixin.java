package com.cart3r.nova.mixin;

import com.cart3r.nova.NovaClient;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true, require = 0)
    private void nova$stretchGameView(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (NovaClient.stretchScreenEnabled && cir.getReturnValue() != null) {
            // Expand the horizontal projection (4:3-style stretched look). A factor below 1.0
            // compresses the picture, which was the cause of the previous broken effect.
            Matrix4f stretched = new Matrix4f(cir.getReturnValue());
            stretched.scale(1.3333334f, 1.0f, 1.0f);
            cir.setReturnValue(stretched);
        }
    }
}
