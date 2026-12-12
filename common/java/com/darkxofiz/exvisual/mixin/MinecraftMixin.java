package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Hooks;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "runTick(Z)V", at = @At("HEAD"), require = 0)
    private void exvisual$frame(boolean tick, CallbackInfo ci) {
        Hooks.frame();
    }

    @Inject(method = "tick()V", at = @At("TAIL"), require = 0)
    private void exvisual$tick(CallbackInfo ci) {
        Hooks.tick();
    }
}
