package com.darkxofiz.exvisual;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Yürürken kol animasyonu (Old Walking). */
public final class Arms {
    private Arms() {
    }

    public static void apply(ModelPart right, ModelPart left, ModelPart rightLeg, ModelPart leftLeg,
                             boolean rightOk, boolean leftOk,
                             boolean rightItem, boolean leftItem, boolean crouch, boolean riding,
                             float limbSwing, float limbSwingAmount) {
        Config c = Config.get();
        if (c.armMode == 0) return;
        // Düz mod: ayaklar da düz dursun, yürürken sallanmasın
        if (c.armMode == 1 && !riding) {
            rightLeg.xRot = 0F;
            rightLeg.yRot = 0F;
            rightLeg.zRot = 0F;
            leftLeg.xRot = 0F;
            leftLeg.yRot = 0F;
            leftLeg.zRot = 0F;
        }
        float s = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
        float p = c.armPower;
        float rb = (rightItem ? -0.31415927F : 0F) + (crouch ? 0.4F : 0F);
        float lb = (leftItem ? -0.31415927F : 0F) + (crouch ? 0.4F : 0F);
        if (rightOk) {
            switch (c.armMode) {
                case 1 -> { right.xRot = rb; right.zRot = 0F; }
                case 2 -> { right.xRot = -1.5707964F + rb * 0.3F; right.zRot = 0F; }
                case 3 -> { right.xRot = -s * 1.5F * p + rb; right.zRot = 0F; }
                case 4 -> { right.xRot = rb; right.zRot = 0.08F + s * 1.1F * p; }
                default -> { }
            }
        }
        if (leftOk) {
            switch (c.armMode) {
                case 1 -> { left.xRot = lb; left.zRot = 0F; }
                case 2 -> { left.xRot = -1.5707964F + lb * 0.3F; left.zRot = 0F; }
                case 3 -> { left.xRot = s * 1.5F * p + lb; left.zRot = 0F; }
                case 4 -> { left.xRot = lb; left.zRot = -0.08F + s * 1.1F * p; }
                default -> { }
            }
        }
    }
}
