package com.darkxofiz.exvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Zıplama şekli ve yürüme izi (sadece görsel, istemci tarafı). */
public final class Effects {
    private static final List<Jump> JUMPS = new ArrayList<>();
    private static final ArrayDeque<double[]> HISTORY = new ArrayDeque<>();
    private static ClientLevel lastLevel;
    private static boolean wasOnGround = true;
    private static int ticks;

    private static final class Jump {
        double x, y, z;
        float yaw;
        int age;
    }

    private Effects() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            JUMPS.clear();
            HISTORY.clear();
            return;
        }
        if (mc.isPaused()) return;
        if (mc.level != lastLevel) {
            lastLevel = mc.level;
            JUMPS.clear();
            HISTORY.clear();
        }
        ticks++;
        Config c = Config.get();

        boolean onGround = Bridge.onGround(player);
        if (c.jumpOn && wasOnGround && !onGround && player.getDeltaMovement().y > 0.2) {
            Jump jump = new Jump();
            jump.x = player.getX();
            // Önceki tick'teki konum zemindir
            jump.y = HISTORY.isEmpty() ? player.getY() - 0.42 : HISTORY.peekLast()[1];
            jump.z = player.getZ();
            jump.yaw = player.getYRot();
            JUMPS.add(jump);
        }
        wasOnGround = onGround;
        tickJumps(c);
        tickTrail(c, player);
    }

    private static void tickJumps(Config c) {
        Iterator<Jump> it = JUMPS.iterator();
        int life = Math.max(4, Math.round(c.jumpTime * 20));
        while (it.hasNext()) {
            Jump jump = it.next();
            if (jump.age >= life || !c.jumpOn) {
                it.remove();
                continue;
            }
            if (jump.age % 2 == 0) {
                double progress = (double) jump.age / life;
                double radius = c.jumpSize * (c.jumpGrow ? 0.4 + 0.9 * progress : 1.0);
                double rad = Math.toRadians(jump.yaw);
                double fx = -Math.sin(rad), fz = Math.cos(rad);
                double rx = -fz, rz = fx;
                List<double[]> points = Shapes.points(c.jumpShape, radius);
                for (int i = 0; i < points.size(); i++) {
                    double[] p = points.get(i);
                    int rgb = c.jumpRainbow ? Col.hsv((i / (float) points.size() + ticks * 0.02f) % 1f, 0.85f, 1f)
                            : c.jumpColor.rgb();
                    spawn(rgb, 0.7f,
                            jump.x + (rx * p[0] + fx * p[1]) * radius,
                            jump.y + 0.06,
                            jump.z + (rz * p[0] + fz * p[1]) * radius,
                            4);
                }
            }
            jump.age++;
        }
    }

    private static void tickTrail(Config c, LocalPlayer player) {
        double[] now = {player.getX(), player.getY(), player.getZ()};
        double[] last = HISTORY.peekLast();
        if (last != null && dist(last, now) > 4.0) HISTORY.clear(); // ışınlanma
        HISTORY.addLast(now);
        // İz oyuncunun 2 tick gerisinden gelir, tam arkasında kalır
        while (HISTORY.size() > 4) HISTORY.removeFirst();
        if (!c.trailOn || HISTORY.size() < 4 || player.isSpectator()) return;

        Iterator<double[]> it = HISTORY.iterator();
        double[] a = it.next();
        double[] b = it.next();
        double length = dist(a, b);
        if (length < 0.02) return;

        int columns = Math.max(1, (int) Math.ceil(length / 0.07));
        int layers = 1 + (int) Math.floor(c.trailHeight / 0.11);
        int life = Math.max(5, Math.round(c.trailTime * 20));
        int rgb = c.trailRainbow ? Col.hsv((ticks * 0.015f) % 1f, 0.85f, 1f) : c.trailColor.rgb();
        for (int i = 0; i < columns; i++) {
            double t = (double) i / columns;
            double x = a[0] + (b[0] - a[0]) * t;
            double y = a[1] + (b[1] - a[1]) * t + c.trailLevel;
            double z = a[2] + (b[2] - a[2]) * t;
            for (int layer = 0; layer < layers; layer++) {
                double py = y - layer * 0.11;
                if (py < a[1] - 0.01 && layer > 0) break; // ayakların altına inme
                spawn(rgb, c.trailThickness, x, py, z, life);
            }
        }
    }

    private static double dist(double[] a, double[] b) {
        double dx = a[0] - b[0], dy = a[1] - b[1], dz = a[2] - b[2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private static void spawn(int rgb, float size, double x, double y, double z, int life) {
        ParticleOptions options = Bridge.dust(rgb, size);
        Particle particle = Minecraft.getInstance().particleEngine.createParticle(options, x, y, z, 0, 0, 0);
        if (particle != null) {
            particle.setParticleSpeed(0, 0, 0);
            particle.setLifetime(life);
        }
    }
}
