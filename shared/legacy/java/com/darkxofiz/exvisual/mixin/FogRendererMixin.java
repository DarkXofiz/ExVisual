package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Config;
import com.darkxofiz.exvisual.Visuals;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Inject(method = "setupColor(Lnet/minecraft/client/Camera;FLnet/minecraft/client/multiplayer/ClientLevel;IF)V",
            at = @At("RETURN"), require = 0)
    private static void exvisual$clear(Camera camera, float partial, ClientLevel level, int distance,
                                       float darken, CallbackInfo ci) {
        Config c = Config.get();
        if (!c.fogOn || camera.getFluidInCamera() != FogType.NONE) return;
        int rgb = c.fog.rgb();
        RenderSystem.clearColor(Visuals.r(rgb), Visuals.g(rgb), Visuals.b(rgb), 0.0F);
    }

    @Inject(method = "levelFogColor()V", at = @At("HEAD"), cancellable = true, require = 0)
    private static void exvisual$color(CallbackInfo ci) {
        Config c = Config.get();
        if (!c.fogOn) return;
        if (Minecraft.getInstance().gameRenderer.getMainCamera().getFluidInCamera() != FogType.NONE) return;
        int rgb = c.fog.rgb();
        RenderSystem.setShaderFogColor(Visuals.r(rgb), Visuals.g(rgb), Visuals.b(rgb));
        ci.cancel();
    }
}
