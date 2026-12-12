package com.darkxofiz.exvisual.mixin;

import com.darkxofiz.exvisual.Config;
import com.darkxofiz.exvisual.Visuals;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "getSkyColor(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void exvisual$sky(Vec3 pos, float partial, CallbackInfoReturnable<Vec3> cir) {
        Config c = Config.get();
        if (!c.skyOn) return;
        int rgb = c.sky.rgb();
        cir.setReturnValue(new Vec3(Visuals.r(rgb), Visuals.g(rgb), Visuals.b(rgb)));
    }

    @Inject(method = "getCloudColor(F)Lnet/minecraft/world/phys/Vec3;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void exvisual$cloud(float partial, CallbackInfoReturnable<Vec3> cir) {
        Config c = Config.get();
        if (!c.cloudOn) return;
        int rgb = c.cloud.rgb();
        cir.setReturnValue(new Vec3(Visuals.r(rgb), Visuals.g(rgb), Visuals.b(rgb)));
    }
}
