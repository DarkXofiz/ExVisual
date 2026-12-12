package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.AlphaSource;
import com.darkxofiz.exvisual.Config;
import com.darkxofiz.exvisual.Gore;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Unique
    private boolean exvisual$pushed;

    @Inject(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), require = 0)
    private void exvisual$head(ItemEntity entity, float yaw, float partial, PoseStack pose,
                               MultiBufferSource buffer, int light, CallbackInfo ci) {
        Config c = Config.get();
        float scale = (c.itemScaleOn ? c.itemScale : 1.0F) * Gore.scale(entity);
        exvisual$pushed = scale != 1.0F;
        if (exvisual$pushed) {
            pose.pushPose();
            pose.scale(scale, scale, scale);
        }
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"), require = 0)
    private void exvisual$tail(ItemEntity entity, float yaw, float partial, PoseStack pose,
                               MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (exvisual$pushed) {
            pose.popPose();
            exvisual$pushed = false;
        }
    }

    @ModifyVariable(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), argsOnly = true, require = 0)
    private MultiBufferSource exvisual$alpha(MultiBufferSource source) {
        Config c = Config.get();
        if (!c.itemAlphaOn) return source;
        return new AlphaSource(source, () -> Config.get().itemAlpha, true, false);
    }
}
