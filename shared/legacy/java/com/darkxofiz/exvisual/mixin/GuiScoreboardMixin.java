package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Config;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiScoreboardMixin {
    @Unique
    private boolean exvisual$moved;

    @Inject(method = "displayScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/scores/Objective;)V",
            at = @At("HEAD"), require = 0)
    private void exvisual$head(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
        Config c = Config.get();
        exvisual$moved = c.scoreboardOn;
        if (exvisual$moved) {
            graphics.pose().pushPose();
            graphics.pose().translate(c.sbX * graphics.guiWidth(), c.sbY * graphics.guiHeight(), 0.0F);
        }
    }

    @Inject(method = "displayScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/scores/Objective;)V",
            at = @At("RETURN"), require = 0)
    private void exvisual$tail(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
        if (exvisual$moved) {
            graphics.pose().popPose();
            exvisual$moved = false;
        }
    }
}
