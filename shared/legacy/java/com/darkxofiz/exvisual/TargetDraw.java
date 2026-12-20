package com.darkxofiz.exvisual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

/**
 * Rakibin üstündeki animasyonlu hedef işareti.
 * İşaret kameraya dönüktür ve rakibin vücudunun önünde çizilir (gövde onu kapatmaz).
 */
final class TargetDraw {
    private static VertexConsumer vc;
    private static Matrix4f mat;
    private static final Vector3f TMP = new Vector3f();
    private static float ox, oy, oz, k;

    private TargetDraw() {
    }

    static void render(PoseStack pose, MultiBufferSource.BufferSource buffers, double cx, double cy, double cz) {
        Config c = Config.get();
        if (!c.targetOn) return;
        float pt = Bridge.partial();
        List<Target.Mark> marks = Target.marks(pt);
        if (marks.isEmpty()) return;

        vc = buffers.getBuffer(RenderType.debugQuads());
        mat = pose.last().pose();
        double t = System.nanoTime() / 1.0e9;
        float speed = c.targetSpeed;
        float spin = (float) (t * 1.2 * speed);

        for (Target.Mark mark : marks) {
            float alpha = 0.95f * mark.alpha;
            if (alpha <= 0.01f) continue;
            Player p = mark.player;
            double x = Mth.lerp((double) pt, p.xo, p.getX());
            double y = Mth.lerp((double) pt, p.yo, p.getY());
            double z = Mth.lerp((double) pt, p.zo, p.getZ());
            float h = p.getBbHeight();
            int rgb = c.targetRainbow ? Col.hsv((float) ((t * 0.2) % 1.0), 0.8f, 1f) : c.targetColor.rgb();
            float size = c.targetSize * Math.max(0.01f, mark.appear);
            int style = Math.floorMod(c.targetStyle, Shapes.TARGET_STYLES.length);

            if (style == 6) {
                scanner(cx, cy, cz, x, y, z, h, size, rgb, alpha, t, speed);
                continue;
            }
            double lift = style == 7 ? h + 0.55 + 0.1 * Math.sin(t * 3 * speed) : h * 0.55;
            if (!center(x - cx, y + lift - cy, z - cz)) continue;

            float breathe = 1f + 0.05f * (float) Math.sin(t * 2.4 * speed);
            float R = 0.8f * size * breathe;
            for (int pass = 0; pass < 2; pass++) {
                float tm = pass == 0 ? 2.6f : 1f;     // ilk geçiş yumuşak parlama
                float am = pass == 0 ? 0.22f : 1f;
                float th = 0.05f * size * tm;
                float a = alpha * am;
                switch (style) {
                    case 0 -> diamond(R, th, spin, 0.38f + 0.06f * (float) Math.sin(t * 2.4 * speed), rgb, a);
                    case 1 -> {
                        circle(R, 0f, (float) (Math.PI * 2), th * 0.5f, rgb, a * 0.28f, false);
                        circle(R, spin * 1.6f, 2.2f, th, rgb, a, true);
                    }
                    case 2 -> corners(R * (1f + 0.12f * (float) Math.sin(t * 4 * speed)), th, 0.28f, rgb, a);
                    case 3 -> {
                        dashes(R, 8, 0.55f, spin * 1.2f, th, rgb, a);
                        dashes(R * 0.72f, 6, 0.5f, -spin * 1.8f, th, rgb, a);
                    }
                    case 4 -> arrows(R * (1f + 0.1f * (float) Math.sin(t * 3 * speed)), spin, 0.22f * size, rgb, a);
                    case 5 -> {
                        square(R * 0.85f, th, spin * 0.8f, rgb, a);
                        square(R * 0.85f, th, -spin * 0.8f + 0.4f, rgb, a);
                    }
                    default -> pointer(size, (float) (t * 2.2 * speed), rgb, a);
                }
            }
        }
        buffers.endBatch(RenderType.debugQuads());
    }

    // ---------- yerleşim ----------

    /** Merkezi görünüm uzayına çevirir ve vücudun önüne (kameraya doğru) kaydırır. */
    private static boolean center(double dx, double dy, double dz) {
        TMP.set((float) dx, (float) dy, (float) dz);
        mat.transformPosition(TMP);
        if (TMP.z > -0.2f) return false; // kameranın arkasında
        float len = TMP.length();
        float f = Math.max(0.35f, 1f - 0.9f / Math.max(len, 0.1f));
        ox = TMP.x * f;
        oy = TMP.y * f;
        oz = TMP.z * f;
        k = f;
        return true;
    }

    private static float X(float u) {
        return ox + u * k;
    }

    private static float Y(float v) {
        return oy + v * k;
    }

    private static int argb(int rgb, float alpha) {
        int a = Math.round(Mth.clamp(alpha, 0f, 1f) * 255f);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    // ---------- çizim parçaları ----------

    private static void seg(float u1, float v1, float u2, float v2, float th, int col) {
        float du = u2 - u1, dv = v2 - v1;
        float len = (float) Math.sqrt(du * du + dv * dv);
        if (len < 1e-5f) return;
        float px = -dv / len * th * 0.5f, py = du / len * th * 0.5f;
        Quads.quad(vc,
                X(u1 + px), Y(v1 + py), oz,
                X(u1 - px), Y(v1 - py), oz,
                X(u2 - px), Y(v2 - py), oz,
                X(u2 + px), Y(v2 + py), oz, col);
    }

    private static void tri(float u1, float v1, float u2, float v2, float u3, float v3, int col) {
        Quads.quad(vc, X(u1), Y(v1), oz, X(u2), Y(v2), oz, X(u3), Y(v3), oz, X(u3), Y(v3), oz, col);
    }

    /** Ekran görüntüsündeki şekil: dönen elmas, her köşesinde iki kollu ayraç. */
    private static void diamond(float R, float th, float angle, float len, int rgb, float a) {
        int col = argb(rgb, a);
        for (int i = 0; i < 4; i++) {
            double t0 = angle + i * Math.PI / 2;
            float x0 = R * (float) Math.cos(t0), y0 = R * (float) Math.sin(t0);
            float xn = R * (float) Math.cos(t0 + Math.PI / 2), yn = R * (float) Math.sin(t0 + Math.PI / 2);
            float xp = R * (float) Math.cos(t0 - Math.PI / 2), yp = R * (float) Math.sin(t0 - Math.PI / 2);
            seg(x0, y0, x0 + (xn - x0) * len, y0 + (yn - y0) * len, th, col);
            seg(x0, y0, x0 + (xp - x0) * len, y0 + (yp - y0) * len, th, col);
        }
    }

    /** Halka: tam çember ya da kuyruğu sönen dönen yay. */
    private static void circle(float R, float start, float sweep, float th, int rgb, float a, boolean tail) {
        int steps = Math.max(8, Math.round(sweep / (float) (Math.PI * 2) * 48f));
        float px = R * (float) Math.cos(start), py = R * (float) Math.sin(start);
        for (int i = 1; i <= steps; i++) {
            float ang = start + sweep * i / steps;
            float nx = R * (float) Math.cos(ang), ny = R * (float) Math.sin(ang);
            float fade = tail ? (float) i / steps : 1f;
            seg(px, py, nx, ny, th, argb(rgb, a * fade));
            px = nx;
            py = ny;
        }
    }

    private static void dashes(float R, int count, float fill, float angle, float th, int rgb, float a) {
        int col = argb(rgb, a);
        float step = (float) (Math.PI * 2 / count);
        for (int i = 0; i < count; i++) {
            float s = angle + i * step;
            float e = s + step * fill;
            float px = R * (float) Math.cos(s), py = R * (float) Math.sin(s);
            for (int j = 1; j <= 4; j++) {
                float ang = s + (e - s) * j / 4f;
                float nx = R * (float) Math.cos(ang), ny = R * (float) Math.sin(ang);
                seg(px, py, nx, ny, th, col);
                px = nx;
                py = ny;
            }
        }
    }

    /** Kilitlenme ayraçları: düz duran dört köşe. */
    private static void corners(float R, float th, float len, int rgb, float a) {
        int col = argb(rgb, a);
        float arm = 2f * R * len;
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                float cx = sx * R, cy = sy * R;
                seg(cx, cy, cx - sx * arm, cy, th, col);
                seg(cx, cy, cx, cy - sy * arm, th, col);
            }
        }
    }

    private static void square(float R, float th, float angle, int rgb, float a) {
        int col = argb(rgb, a);
        for (int i = 0; i < 4; i++) {
            double t0 = angle + Math.PI / 4 + i * Math.PI / 2;
            double t1 = t0 + Math.PI / 2;
            float s = R * 1.4142f;
            seg(s * (float) Math.cos(t0), s * (float) Math.sin(t0), s * (float) Math.cos(t1), s * (float) Math.sin(t1), th, col);
        }
    }

    /** Merkeze bakan dört ok ucu, dönerek nefes alır. */
    private static void arrows(float R, float angle, float w, int rgb, float a) {
        int col = argb(rgb, a);
        for (int i = 0; i < 4; i++) {
            float ang = angle + i * (float) (Math.PI / 2);
            float c = (float) Math.cos(ang), s = (float) Math.sin(ang);
            float tipX = R * 0.74f * c, tipY = R * 0.74f * s;
            float bx = R * 1.05f * c, by = R * 1.05f * s;
            tri(tipX, tipY, bx - s * w * 0.5f, by + c * w * 0.5f, bx + s * w * 0.5f, by - c * w * 0.5f, col);
        }
    }

    /** Kafanın üstünde zıplayan, kendi etrafında dönen ok. */
    private static void pointer(float size, float spinPhase, int rgb, float a) {
        int col = argb(rgb, a);
        float w = 0.22f * size * Math.max(0.08f, Math.abs((float) Math.cos(spinPhase)));
        float hgt = 0.22f * size;
        tri(0f, -hgt, -w, hgt * 0.55f, w, hgt * 0.55f, col);
    }

    // ---------- dünya uzayında: yukarı aşağı gezen tarayıcı halka ----------

    private static void world(double x, double y, double z, double cx, double cy, double cz, float[] out) {
        TMP.set((float) (x - cx), (float) (y - cy), (float) (z - cz));
        mat.transformPosition(TMP);
        out[0] = TMP.x;
        out[1] = TMP.y;
        out[2] = TMP.z;
    }

    private static void scanner(double cx, double cy, double cz, double x, double y, double z, float h,
                                float size, int rgb, float alpha, double t, float speed) {
        float radius = 0.62f * size;
        int steps = 32;
        float[] p1 = new float[3], p2 = new float[3], p3 = new float[3], p4 = new float[3];
        for (int ring = 0; ring < 5; ring++) {
            double phase = t * 1.6 * speed - ring * 0.14;
            double yy = y + h * (0.5 + 0.5 * Math.sin(phase));
            float a = alpha * (ring == 0 ? 1f : 0.45f / ring);
            int col = argb(rgb, a);
            float band = 0.07f * size;
            for (int i = 0; i < steps; i++) {
                double a1 = Math.PI * 2 * i / steps, a2 = Math.PI * 2 * (i + 1) / steps;
                double x1 = x + radius * Math.cos(a1), z1 = z + radius * Math.sin(a1);
                double x2 = x + radius * Math.cos(a2), z2 = z + radius * Math.sin(a2);
                world(x1, yy, z1, cx, cy, cz, p1);
                world(x2, yy, z2, cx, cy, cz, p2);
                world(x2, yy + band, z2, cx, cy, cz, p3);
                world(x1, yy + band, z1, cx, cy, cz, p4);
                if (p1[2] > -0.1f && p2[2] > -0.1f) continue; // kameranın arkası
                Quads.quad(vc, p1[0], p1[1], p1[2], p2[0], p2[1], p2[2], p3[0], p3[1], p3[2], p4[0], p4[1], p4[2], col);
            }
        }
    }
}
