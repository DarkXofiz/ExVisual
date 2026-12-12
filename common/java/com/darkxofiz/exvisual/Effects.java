package com.darkxofiz.exvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Zıplama şekli ve yürüme izi (sadece görsel, istemci tarafı). */
public final class Effects {
    private static final List<Jump> JUMPS = new ArrayList<>();
    /** İzin geçtiği noktalar (çizimi sürüme özel kod yapar). */
    public static final List<TrailPoint> TRAIL = new ArrayList<>();
    public static int ticks;

    private static ClientLevel lastLevel;
    private static boolean wasOnGround = true;
    private static double prevY;

    private static final class Jump {
        double x, y, z;
        float yaw;
        int age;
    }

    public static final class TrailPoint {
        public final double x, y, z;
        public final int tick;
        boolean spawned;

        TrailPoint(double x, double y, double z, int tick) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.tick = tick;
        }
    }

    private Effects() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            JUMPS.clear();
            TRAIL.clear();
            return;
        }
        if (mc.isPaused()) return;
        if (mc.level != lastLevel) {
            lastLevel = mc.level;
            JUMPS.clear();
            TRAIL.clear();
        }
        ticks++;
        Config c = Config.get();

        boolean onGround = Bridge.onGround(player);
        if (c.jumpOn && wasOnGround && !onGround && player.getDeltaMovement().y > 0.2) {
            Jump jump = new Jump();
            jump.x = player.getX();
            jump.y = prevY != 0 ? prevY : player.getY() - 0.42;
            jump.z = player.getZ();
            jump.yaw = player.getYRot();
            JUMPS.add(jump);
        }
        wasOnGround = onGround;
        prevY = player.getY();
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
            if (jump.age % 3 == 0) {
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
                            6);
                }
            }
            jump.age++;
        }
    }

    private static void tickTrail(Config c, LocalPlayer player) {
        if (!c.trailOn || player.isSpectator()) {
            TRAIL.clear();
            return;
        }
        int life = Math.max(5, Math.round(c.trailTime * 20));
        TRAIL.removeIf(p -> ticks - p.tick > life);

        double x = player.getX(), y = player.getY(), z = player.getZ();
        if (!TRAIL.isEmpty()) {
            TrailPoint last = TRAIL.get(TRAIL.size() - 1);
            double d = Math.sqrt((x - last.x) * (x - last.x) + (y - last.y) * (y - last.y) + (z - last.z) * (z - last.z));
            if (d > 4.0) TRAIL.clear(); // ışınlanma
            else if (d < 0.25) return;
        }
        TRAIL.add(new TrailPoint(x, y, z, ticks));

        // Çizgi çizilemeyen sürümlerde (1.21.11) seyrek ve arkadan partikül
        if (!Bridge.TRAIL_RIBBON) {
            for (TrailPoint p : TRAIL) {
                double dx = p.x - x, dz = p.z - z;
                if (p.spawned || Math.sqrt(dx * dx + dz * dz) < 0.9) continue;
                p.spawned = true;
                int rgb = c.trailRainbow ? Col.hsv((ticks * 0.015f) % 1f, 0.85f, 1f) : c.trailColor.rgb();
                spawn(rgb, c.trailThickness, p.x, p.y + c.trailLevel, p.z, life);
            }
        }
    }

    /** Verilen noktada hareketsiz bir toz partikülü bırakır. */
    static void spawn(int rgb, float size, double x, double y, double z, int life) {
        ParticleOptions options = Bridge.dust(rgb, size);
        Particle particle = Minecraft.getInstance().particleEngine.createParticle(options, x, y, z, 0, 0, 0);
        if (particle != null) {
            particle.setParticleSpeed(0, 0, 0);
            particle.setLifetime(life);
        }
    }
}
