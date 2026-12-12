package com.darkxofiz.exvisual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Öldürülen oyuncunun kendi modeli 6 parçaya ayrılır (kafa, gövde, 2 kol, 2 bacak),
 * parçalar fizikle savrulur, yere düşüp yatar, 5 sn sonra yavaşça yok olur.
 */
public final class Ragdoll {
    private static final int STAY = 100;
    private static final int FADE = 40;
    private static final Random RANDOM = new Random();

    /** Parça merkezleri (model uzayı, piksel): kafa, gövde, sağ kol, sol kol, sağ bacak, sol bacak. */
    private static final float[][] CENTER = {
            {0f, -4f, 0f}, {0f, 6f, 0f}, {-6f, 6f, 0f}, {6f, 6f, 0f}, {-1.9f, 18f, 0f}, {1.9f, 18f, 0f}
    };
    private static final float[] HALF = {0.25f, 0.13f, 0.13f, 0.13f, 0.13f, 0.13f};

    private static final List<Body> BODIES = new ArrayList<>();
    private static int ticks;

    private static final class Part {
        int kind;
        double x, y, z, px, py, pz;
        double vx, vy, vz;
        float rx, ry, rz, prx, pry, prz;
        float vrx, vry, vrz;
        boolean hit;
    }

    private static final class Body {
        final List<Part> parts = new ArrayList<>();
        ResourceLocation skin;
        PlayerModel<AbstractClientPlayer> model;
        int born;
    }

    private Ragdoll() {
    }

    public static void clear() {
        BODIES.clear();
    }

    public static void spawn(ClientLevel level, AbstractClientPlayer victim) {
        Minecraft mc = Minecraft.getInstance();
        EntityRenderer<?> renderer = mc.getEntityRenderDispatcher().getRenderer(victim);
        if (!(renderer instanceof PlayerRenderer playerRenderer) || mc.player == null) return;

        Body body = new Body();
        body.model = playerRenderer.getModel();
        body.skin = Bridge.skin(victim);
        body.born = ticks;

        double yaw = Math.toRadians(180.0 - victim.yBodyRot);
        double cos = Math.cos(yaw), sin = Math.sin(yaw);
        // Vuruş yönüne doğru savrulsun (benden uzağa)
        double kx = victim.getX() - mc.player.getX();
        double kz = victim.getZ() - mc.player.getZ();
        double kl = Math.max(0.001, Math.sqrt(kx * kx + kz * kz));
        kx = kx / kl * 0.18;
        kz = kz / kl * 0.18;

        for (int k = 0; k < 6; k++) {
            Part p = new Part();
            p.kind = k;
            double lx = -CENTER[k][0] / 16.0;
            double ly = 1.501 - CENTER[k][1] / 16.0;
            double lz = CENTER[k][2] / 16.0;
            p.x = p.px = victim.getX() + lx * cos + lz * sin;
            p.y = p.py = victim.getY() + ly;
            p.z = p.pz = victim.getZ() - lx * sin + lz * cos;
            p.vx = kx + (RANDOM.nextDouble() - 0.5) * 0.30 + lx * 0.25;
            p.vz = kz + (RANDOM.nextDouble() - 0.5) * 0.30;
            p.vy = 0.12 + RANDOM.nextDouble() * 0.25 + (k == 0 ? 0.15 : 0.0);
            p.rx = p.prx = 0f;
            p.ry = p.pry = (float) yaw;
            p.rz = p.prz = 0f;
            p.vrx = (RANDOM.nextFloat() - 0.5f) * 0.8f;
            p.vry = (RANDOM.nextFloat() - 0.5f) * 0.5f;
            p.vrz = (RANDOM.nextFloat() - 0.5f) * 0.8f;
            body.parts.add(p);
        }
        BODIES.add(body);
    }

    public static void tick(ClientLevel level) {
        ticks++;
        Iterator<Body> it = BODIES.iterator();
        while (it.hasNext()) {
            Body body = it.next();
            int age = ticks - body.born;
            if (age >= STAY + FADE) {
                it.remove();
                continue;
            }
            for (Part p : body.parts) step(level, p, age);
        }
    }

    private static ParticleOptions blood() {
        return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState());
    }

    private static AABB box(double x, double y, double z, double h) {
        return new AABB(x - h, y - h, z - h, x + h, y + h, z + h);
    }

    private static void step(ClientLevel level, Part p, int age) {
        p.px = p.x;
        p.py = p.y;
        p.pz = p.z;
        p.prx = p.rx;
        p.pry = p.ry;
        p.prz = p.rz;
        double h = HALF[p.kind];

        p.vy = (p.vy - 0.08) * 0.98;
        p.vx *= 0.98;
        p.vz *= 0.98;
        boolean ground = false;

        double ny = p.y + p.vy;
        if (!level.noCollision(box(p.x, ny, p.z, h))) {
            if (p.vy < 0) ground = true;
            if (p.vy < -0.12 && !p.hit) {
                p.hit = true;
                for (int i = 0; i < 8; i++) {
                    level.addParticle(blood(), p.x, p.y - h, p.z,
                            (RANDOM.nextDouble() - 0.5) * 0.3, RANDOM.nextDouble() * 0.25, (RANDOM.nextDouble() - 0.5) * 0.3);
                }
                for (int i = 0; i < 3; i++) {
                    Effects.spawn((0x70 + RANDOM.nextInt(0x40)) << 16, 1.0f + RANDOM.nextFloat() * 0.7f,
                            p.x + (RANDOM.nextDouble() - 0.5) * 0.8, p.y - h + 0.03, p.z + (RANDOM.nextDouble() - 0.5) * 0.8,
                            Math.max(10, STAY + FADE - age));
                }
            }
            p.vy = Math.abs(p.vy) > 0.12 ? -p.vy * 0.3 : 0.0;
        } else {
            p.y = ny;
        }
        double nx = p.x + p.vx;
        if (!level.noCollision(box(nx, p.y, p.z, h))) p.vx *= -0.4; else p.x = nx;
        double nz = p.z + p.vz;
        if (!level.noCollision(box(p.x, p.y, nz, h))) p.vz *= -0.4; else p.z = nz;

        p.rx += p.vrx;
        p.ry += p.vry;
        p.rz += p.vrz;

        if (ground) {
            p.vx *= 0.7;
            p.vz *= 0.7;
            p.vrx *= 0.6f;
            p.vry *= 0.6f;
            p.vrz *= 0.6f;
            if (p.kind != 0) {
                // Uzuvlar yere yatar (uzun eksen yatay)
                float tx = (float) (Math.round((p.rx - Math.PI / 2) / Math.PI) * Math.PI + Math.PI / 2);
                float tz = (float) (Math.round(p.rz / Math.PI) * Math.PI);
                p.rx += (tx - p.rx) * 0.2f;
                p.rz += (tz - p.rz) * 0.2f;
            }
        } else if (age < 40 && age % 2 == 0) {
            // Havadayken kan damlar
            level.addParticle(blood(), p.x, p.y, p.z, 0.0, 0.0, 0.0);
        }
    }

    private static ModelPart main(PlayerModel<?> m, int kind) {
        return switch (kind) {
            case 0 -> m.head;
            case 1 -> m.body;
            case 2 -> m.rightArm;
            case 3 -> m.leftArm;
            case 4 -> m.rightLeg;
            default -> m.leftLeg;
        };
    }

    private static ModelPart overlay(PlayerModel<?> m, int kind) {
        return switch (kind) {
            case 0 -> m.hat;
            case 1 -> m.jacket;
            case 2 -> m.rightSleeve;
            case 3 -> m.leftSleeve;
            case 4 -> m.rightPants;
            default -> m.leftPants;
        };
    }

    public static void render(PoseStack pose, MultiBufferSource.BufferSource buffers, double cx, double cy, double cz) {
        if (BODIES.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        double pt = Bridge.partial();

        for (Body body : BODIES) {
            int age = ticks - body.born;
            float alpha = age > STAY ? Math.max(0f, 1f - (float) (age - STAY + pt) / FADE) : 1f;
            if (alpha <= 0.02f) continue;
            RenderType type = RenderType.entityTranslucent(body.skin);

            for (Part p : body.parts) {
                double x = p.px + (p.x - p.px) * pt;
                double y = p.py + (p.y - p.py) * pt;
                double z = p.pz + (p.z - p.pz) * pt;
                float rx = p.prx + (p.rx - p.prx) * (float) pt;
                float ry = p.pry + (p.ry - p.pry) * (float) pt;
                float rz = p.prz + (p.rz - p.prz) * (float) pt;

                ModelPart main = main(body.model, p.kind);
                ModelPart over = overlay(body.model, p.kind);
                main.resetPose();
                over.resetPose();
                over.copyFrom(main);

                VertexConsumer vc = buffers.getBuffer(type);
                if (alpha < 0.999f) vc = new AlphaConsumer(vc, alpha);
                int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(x, y, z));

                pose.pushPose();
                pose.translate(x - cx, y - cy, z - cz);
                pose.mulPose(new Quaternionf().rotationYXZ(ry, rx, rz));
                pose.scale(-1f, -1f, 1f);
                pose.translate(-CENTER[p.kind][0] / 16f, -CENTER[p.kind][1] / 16f, -CENTER[p.kind][2] / 16f);
                main.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
                if (over.visible) over.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
            buffers.endBatch(type);
        }
    }
}
