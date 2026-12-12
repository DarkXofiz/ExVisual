package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Config;
import com.darkxofiz.exvisual.Visuals;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Inject(method = "computeFogColor", at = @At("RETURN"), cancellable = true, require = 0)
    private void exvisual$fog(CallbackInfoReturnable<Vector4f> cir) {
        Config c = Config.get();
        if (!c.fogOn) return;
        Vector4f original = cir.getReturnValue();
        if (original == null) return;
        int rgb = c.fog.rgb();
        cir.setReturnValue(new Vector4f(Visuals.r(rgb), Visuals.g(rgb), Visuals.b(rgb), original.w()));
    }
}
