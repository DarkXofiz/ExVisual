package com.darkxofiz.exvisual;

/** Renk: ton, doygunluk, parlaklık (0..1). */
public final class Col {
    public float h, s, v;

    public Col(float h, float s, float v) {
        this.h = h;
        this.s = s;
        this.v = v;
    }

    public int rgb() {
        return hsv(h, s, v);
    }

    public static int hsv(float h, float s, float v) {
        return java.awt.Color.HSBtoRGB(h, s, v) & 0xFFFFFF;
    }
}
