package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Gore;
import com.darkxofiz.exvisual.Visuals;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** PvP: rakibin içine girince rakip şeffaflaşır (1.21.11). */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"), require = 0)
    private void exvisual$extract(LivingEntity entity, LivingEntityRenderState state, float partial, CallbackInfo ci) {
        if (Gore.hidden(entity)) {
            Visuals.STATE_HIDE.add(state);
        } else {
            Visuals.STATE_HIDE.remove(state);
        }
        float alpha = Visuals.alphaFor(entity);
        if (alpha < 1.0F) {
            Visuals.STATE_ALPHA.put(state, alpha);
        } else {
            Visuals.STATE_ALPHA.remove(state);
        }
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void exvisual$head(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                               CameraRenderState camera, CallbackInfo ci) {
        if (Visuals.STATE_HIDE.contains(state)) {
            Visuals.entityAlpha = 1.0F;
            ci.cancel();
            return;
        }
        Float alpha = Visuals.STATE_ALPHA.get(state);
        Visuals.entityAlpha = alpha == null ? 1.0F : alpha;
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At("RETURN"), require = 0)
    private void exvisual$tail(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                               CameraRenderState camera, CallbackInfo ci) {
        Visuals.entityAlpha = 1.0F;
    }

    @ModifyVariable(method = "getRenderType", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private boolean exvisual$translucent(boolean translucent) {
        return translucent || Visuals.entityAlpha < 1.0F;
    }

    @Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true, require = 0)
    private void exvisual$tint(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        if (Visuals.entityAlpha < 1.0F) {
            int a = Math.max(8, Math.round(Visuals.entityAlpha * 255F));
            cir.setReturnValue((a << 24) | 0xFFFFFF);
        }
    }
}
