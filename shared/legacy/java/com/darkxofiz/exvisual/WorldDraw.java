package com.darkxofiz.exvisual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Dünyaya çizim: oyuncu hitbox'ları ve arkadaki düz çizgi. */
public final class WorldDraw {
    private WorldDraw() {
    }

    public static void render(PoseStack pose, MultiBufferSource.BufferSource buffers, double cx, double cy, double cz) {
        Minecraft mc = Minecraft.getInstance();
        Config c = Config.get();
        if (mc.level == null || mc.player == null) return;
        if (Bridge.RAGDOLL) Ragdoll.render(pose, buffers, cx, cy, cz);
        if (Bridge.TARGET) TargetDraw.render(pose, buffers, cx, cy, cz);

        if (c.hitboxOn) {
            float pt = 0f;
            VertexConsumer lines = null;
            int rgb = 0;
            for (Player p : mc.level.players()) {
                if (p == mc.player || p.isRemoved() || p.distanceToSqr(mc.player) > 4096.0) continue;
                if (lines == null) {
                    pt = Bridge.partial();
                    rgb = c.hitboxRainbow ? Col.hsv((System.currentTimeMillis() % 4000L) / 4000f, 0.85f, 1f)
                            : c.hitboxColor.rgb();
                    lines = buffers.getBuffer(RenderType.lines());
                }
                double ix = Mth.lerp((double) pt, p.xo, p.getX());
                double iy = Mth.lerp((double) pt, p.yo, p.getY());
                double iz = Mth.lerp((double) pt, p.zo, p.getZ());
                AABB box = p.getBoundingBox().move(ix - p.getX() - cx, iy - p.getY() - cy, iz - p.getZ() - cz);
                LevelRenderer.renderLineBox(pose, lines, box, Visuals.r(rgb), Visuals.g(rgb), Visuals.b(rgb), 1f);
            }
            if (lines != null) buffers.endBatch(RenderType.lines());
        }

        List<Effects.TrailPoint> pts = Effects.TRAIL;
        if (c.trailOn && pts.size() > 1) {
            int life = Math.max(5, Math.round(c.trailTime * 20));
            double px = mc.player.getX(), pz = mc.player.getZ();
            double th = 0.025 * c.trailThickness;
            boolean drew = false;
            for (int i = 1; i < pts.size(); i++) {
                Effects.TrailPoint a = pts.get(i - 1), b = pts.get(i);
                double len = Math.sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) + (a.z - b.z) * (a.z - b.z));
                if (len > 1.5) continue;
                // Oyuncunun içine girmesin: en az 0.8 blok arkasında başlasın
                if (horizontal(a.x, a.z, px, pz) < 0.8 || horizontal(b.x, b.z, px, pz) < 0.8) continue;
                int age = Effects.ticks - b.tick;
                float fade = Mth.clamp((life - age) / (life * 0.3f), 0f, 1f);
                if (fade <= 0f) continue;
                int rgb = c.trailRainbow ? Col.hsv((i * 0.03f + Effects.ticks * 0.01f) % 1f, 0.85f, 1f)
                        : c.trailColor.rgb();
                double top = Math.max(a.y, b.y) + c.trailLevel + th;
                double bottom = Math.min(a.y, b.y) + c.trailLevel - c.trailHeight - th;
                AABB box = new AABB(Math.min(a.x, b.x) - th, bottom, Math.min(a.z, b.z) - th,
                        Math.max(a.x, b.x) + th, top, Math.max(a.z, b.z) + th).move(-cx, -cy, -cz);
                DebugRenderer.renderFilledBox(pose, buffers, box, Visuals.r(rgb), Visuals.g(rgb), Visuals.b(rgb), 0.9f * fade);
                drew = true;
            }
            if (drew) buffers.endBatch(RenderType.debugFilledBox());
        }
    }

    private static double horizontal(double x, double z, double px, double pz) {
        return Math.sqrt((x - px) * (x - px) + (z - pz) * (z - pz));
    }
}
