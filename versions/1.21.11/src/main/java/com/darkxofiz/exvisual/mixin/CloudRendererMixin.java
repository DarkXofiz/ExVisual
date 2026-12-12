package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Config;
import net.minecraft.client.renderer.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {
    /** İlk int parametre bulut rengidir (ARGB). */
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private int exvisual$color(int argb) {
        Config c = Config.get();
        if (!c.cloudOn) return argb;
        int alpha = (argb >>> 24) == 0 ? 0xFF : (argb >>> 24);
        return (alpha << 24) | c.cloud.rgb();
    }
}
