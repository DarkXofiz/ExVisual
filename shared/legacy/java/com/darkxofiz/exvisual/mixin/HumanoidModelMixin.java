package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Arms;
import com.darkxofiz.exvisual.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Old Walking: kol animasyonu. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"), require = 0)
    private void exvisual$arms(LivingEntity entity, float limbSwing, float limbSwingAmount, float age,
                               float yaw, float pitch, CallbackInfo ci) {
        Config c = Config.get();
        if (c.armMode == 0) return;
        if (!c.armEveryone && entity != Minecraft.getInstance().player) return;
        HumanoidModel<?> m = (HumanoidModel<?>) (Object) this;
        if (m.attackTime > 0.0F) return;
        String right = m.rightArmPose.name();
        String left = m.leftArmPose.name();
        boolean rightOk = right.equals("EMPTY") || right.equals("ITEM");
        boolean leftOk = left.equals("EMPTY") || left.equals("ITEM");
        Arms.apply(m.rightArm, m.leftArm, m.rightLeg, m.leftLeg, rightOk, leftOk,
                right.equals("ITEM"), left.equals("ITEM"), m.crouching, m.riding, limbSwing, limbSwingAmount);
    }
}
