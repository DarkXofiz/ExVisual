package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Arms;
import com.darkxofiz.exvisual.Config;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Old Walking: kol animasyonu (1.21.11). */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
            at = @At("RETURN"), require = 0)
    private void exvisual$arms(HumanoidRenderState state, CallbackInfo ci) {
        if (Config.get().armMode == 0) return;
        if (state.attackTime > 0.0F) return;
        HumanoidModel<?> m = (HumanoidModel<?>) (Object) this;
        String right = state.rightArmPose.name();
        String left = state.leftArmPose.name();
        boolean rightOk = right.equals("EMPTY") || right.equals("ITEM");
        boolean leftOk = left.equals("EMPTY") || left.equals("ITEM");
        Arms.apply(m.rightArm, m.leftArm, m.rightLeg, m.leftLeg, rightOk, leftOk,
                right.equals("ITEM"), left.equals("ITEM"), state.isCrouching, false,
                state.walkAnimationPos, state.walkAnimationSpeed);
    }
}
