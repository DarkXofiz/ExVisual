package com.darkxofiz.exvisual;

import com.mojang.blaze3d.vertex.VertexConsumer;

/** Düz renkli dörtgen yazar (1.20.1). Her iki yönden görünsün diye iki sarım yönüyle. */
public final class Quads {
    private Quads() {
    }

    public static void quad(VertexConsumer vc, float x1, float y1, float z1, float x2, float y2, float z2,
                            float x3, float y3, float z3, float x4, float y4, float z4, int argb) {
        int a = (argb >>> 24) & 255, r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        vc.vertex(x1, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(x2, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(x3, y3, z3).color(r, g, b, a).endVertex();
        vc.vertex(x4, y4, z4).color(r, g, b, a).endVertex();
        vc.vertex(x4, y4, z4).color(r, g, b, a).endVertex();
        vc.vertex(x3, y3, z3).color(r, g, b, a).endVertex();
        vc.vertex(x2, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(x1, y1, z1).color(r, g, b, a).endVertex();
    }
}
