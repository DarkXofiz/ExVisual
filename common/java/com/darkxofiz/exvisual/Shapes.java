package com.darkxofiz.exvisual;

import java.util.ArrayList;
import java.util.List;

/** Zıplama şekilleri. Noktalar yarıçapı 1 olan düzlemde: x = sağ, z = ileri. */
public final class Shapes {
    public static final String[] NAMES = {
            "Daire", "Çift Daire", "Kare", "Üçgen", "Beşgen", "Altıgen", "Yıldız",
            "Kalp", "Elmas", "Kar Tanesi", "Spiral", "Çiçek", "Artı", "Sonsuz"
    };

    public static final String[] TARGET_STYLES = {
            "Elmas", "Halka", "Köşeler", "Çift Halka", "Oklar", "Yıldız", "Tarayıcı", "Üst Ok"
    };

    private Shapes() {
    }

    public static List<double[]> points(int shape, double radius) {
        List<double[]> out = new ArrayList<>();
        double step = 0.15 / Math.max(0.15, radius);
        switch (Math.floorMod(shape, NAMES.length)) {
            case 0 -> circle(out, 1.0, step);
            case 1 -> {
                circle(out, 1.0, step);
                circle(out, 0.6, step);
            }
            case 2 -> polygon(out, 4, Math.PI / 4, step);
            case 3 -> polygon(out, 3, Math.PI / 2, step);
            case 4 -> polygon(out, 5, Math.PI / 2, step);
            case 5 -> polygon(out, 6, 0, step);
            case 6 -> star(out, step);
            case 7 -> {
                for (double t = 0; t < Math.PI * 2; t += step * 0.8) {
                    double x = 16 * Math.pow(Math.sin(t), 3);
                    double z = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t);
                    out.add(new double[]{x / 16.0, z / 16.0});
                }
            }
            case 8 -> {
                line(out, 0, 1, 0.65, 0, step);
                line(out, 0.65, 0, 0, -1, step);
                line(out, 0, -1, -0.65, 0, step);
                line(out, -0.65, 0, 0, 1, step);
            }
            case 9 -> {
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI / 3 * i;
                    double cx = Math.cos(a), cz = Math.sin(a);
                    line(out, 0, 0, cx, cz, step);
                    for (int side = -1; side <= 1; side += 2) {
                        double b = a + side * Math.PI / 4;
                        line(out, cx * 0.6, cz * 0.6, cx * 0.6 + Math.cos(b) * 0.3, cz * 0.6 + Math.sin(b) * 0.3, step);
                    }
                }
            }
            case 10 -> {
                for (double t = 0; t < Math.PI * 6; t += step * 1.6) {
                    double r = t / (Math.PI * 6);
                    out.add(new double[]{Math.cos(t) * r, Math.sin(t) * r});
                }
            }
            case 11 -> {
                for (double t = 0; t < Math.PI * 2; t += step * 0.6) {
                    double r = 0.6 + 0.4 * Math.cos(6 * t);
                    out.add(new double[]{Math.cos(t) * r, Math.sin(t) * r});
                }
            }
            case 12 -> {
                line(out, -1, 0, 1, 0, step);
                line(out, 0, -1, 0, 1, step);
            }
            default -> {
                for (double t = 0; t < Math.PI * 2; t += step * 0.8) {
                    double d = 1 + Math.sin(t) * Math.sin(t);
                    out.add(new double[]{Math.cos(t) / d, Math.sin(t) * Math.cos(t) / d});
                }
            }
        }
        return out;
    }

    private static void circle(List<double[]> out, double r, double step) {
        for (double t = 0; t < Math.PI * 2; t += step / r) {
            out.add(new double[]{Math.cos(t) * r, Math.sin(t) * r});
        }
    }

    private static void polygon(List<double[]> out, int sides, double start, double step) {
        for (int i = 0; i < sides; i++) {
            double a = start + Math.PI * 2 * i / sides;
            double b = start + Math.PI * 2 * (i + 1) / sides;
            line(out, Math.cos(a), Math.sin(a), Math.cos(b), Math.sin(b), step);
        }
    }

    private static void star(List<double[]> out, double step) {
        for (int i = 0; i < 10; i++) {
            double a = Math.PI / 2 + Math.PI * i / 5;
            double b = Math.PI / 2 + Math.PI * (i + 1) / 5;
            double ra = i % 2 == 0 ? 1.0 : 0.45;
            double rb = i % 2 == 0 ? 0.45 : 1.0;
            line(out, Math.cos(a) * ra, Math.sin(a) * ra, Math.cos(b) * rb, Math.sin(b) * rb, step);
        }
    }

    private static void line(List<double[]> out, double x1, double z1, double x2, double z2, double step) {
        int count = Math.max(1, (int) Math.ceil(Math.hypot(x2 - x1, z2 - z1) / step));
        for (int i = 0; i <= count; i++) {
            double t = (double) i / count;
            out.add(new double[]{x1 + (x2 - x1) * t, z1 + (z2 - z1) * t});
        }
    }
}
