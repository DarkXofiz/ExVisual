package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Config;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Unique
    private boolean exvisual$pushed;

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At("HEAD"), require = 0)
    private void exvisual$head(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                               CameraRenderState camera, CallbackInfo ci) {
        Config c = Config.get();
        exvisual$pushed = c.itemScaleOn;
        if (exvisual$pushed) {
            pose.pushPose();
            pose.scale(c.itemScale, c.itemScale, c.itemScale);
        }
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At("RETURN"), require = 0)
    private void exvisual$tail(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                               CameraRenderState camera, CallbackInfo ci) {
        if (exvisual$pushed) {
            pose.popPose();
            exvisual$pushed = false;
        }
    }
}
