package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Config;
import com.darkxofiz.exvisual.Visuals;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Şeffaf rakipte zırhı gizle. */
@Mixin(HumanoidArmorLayer.class)
public abstract class ArmorLayerMixin {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true, require = 0)
    private void exvisual$hide(CallbackInfo ci) {
        if (Config.get().fadeOn && Config.get().fadeHideArmor && Visuals.entityAlpha < 1.0F) ci.cancel();
    }
}
