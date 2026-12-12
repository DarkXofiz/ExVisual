package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Config;
import com.darkxofiz.exvisual.Gore;
import com.darkxofiz.exvisual.Visuals;
import net.minecraft.world.entity.item.ItemEntity;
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

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL"), require = 0)
    private void exvisual$extract(ItemEntity entity, ItemEntityRenderState state, float partial, CallbackInfo ci) {
        float scale = Gore.scale(entity);
        if (scale != 1.0F) {
            Visuals.STATE_SCALE.put(state, scale);
        } else {
            Visuals.STATE_SCALE.remove(state);
        }
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At("HEAD"), require = 0)
    private void exvisual$head(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                               CameraRenderState camera, CallbackInfo ci) {
        Config c = Config.get();
        Float extra = Visuals.STATE_SCALE.get(state);
        float scale = (c.itemScaleOn ? c.itemScale : 1.0F) * (extra == null ? 1.0F : extra);
        exvisual$pushed = scale != 1.0F;
        if (exvisual$pushed) {
            pose.pushPose();
            pose.scale(scale, scale, scale);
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
