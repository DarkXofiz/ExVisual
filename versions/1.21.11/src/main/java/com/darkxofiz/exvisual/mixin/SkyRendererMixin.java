package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Config;
import com.darkxofiz.exvisual.Visuals;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {
    @ModifyVariable(method = "renderSkyDisc", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private float exvisual$r(float value) {
        Config c = Config.get();
        return c.skyOn ? Visuals.r(c.sky.rgb()) : value;
    }

    @ModifyVariable(method = "renderSkyDisc", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private float exvisual$g(float value) {
        Config c = Config.get();
        return c.skyOn ? Visuals.g(c.sky.rgb()) : value;
    }

    @ModifyVariable(method = "renderSkyDisc", at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 0)
    private float exvisual$b(float value) {
        Config c = Config.get();
        return c.skyOn ? Visuals.b(c.sky.rgb()) : value;
    }
}
