package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.WorldDraw;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Her karede çalışan dünya çizim noktası. */
@Mixin(DebugRenderer.class)
public abstract class DebugRendererMixin {
    private static boolean exvisual$failed;

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;DDD)V",
            at = @At("RETURN"), require = 0)
    private void exvisual$draw(PoseStack pose, MultiBufferSource.BufferSource buffers,
                               double camX, double camY, double camZ, CallbackInfo ci) {
        if (exvisual$failed) return;
        try {
            WorldDraw.render(pose, buffers, camX, camY, camZ);
        } catch (Throwable t) {
            exvisual$failed = true;
            System.err.println("[ExVisual] Cizim hatasi, cizim kapatildi: " + t);
            t.printStackTrace();
        }
    }
}
