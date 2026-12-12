package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.AlphaSource;
import com.darkxofiz.exvisual.Config;
import com.darkxofiz.exvisual.Gore;
import com.darkxofiz.exvisual.Visuals;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** PvP: rakibin içine girince rakip şeffaflaşır. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void exvisual$head(LivingEntity entity, float yaw, float partial, PoseStack pose,
                               MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (Gore.hidden(entity)) {
            Visuals.entityAlpha = 1.0F;
            ci.cancel();
            return;
        }
        Visuals.entityAlpha = Visuals.alphaFor(entity);
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"), require = 0)
    private void exvisual$tail(LivingEntity entity, float yaw, float partial, PoseStack pose,
                               MultiBufferSource buffer, int light, CallbackInfo ci) {
        Visuals.entityAlpha = 1.0F;
    }

    @ModifyVariable(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), argsOnly = true, require = 0)
    private MultiBufferSource exvisual$wrap(MultiBufferSource source) {
        if (!Config.get().fadeOn) return source;
        return new AlphaSource(source, () -> Visuals.entityAlpha, false, true);
    }

    /** Saydam çizim türünü zorla. */
    @ModifyVariable(method = "getRenderType", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private boolean exvisual$translucent(boolean translucent) {
        return translucent || Visuals.entityAlpha < 1.0F;
    }
}
