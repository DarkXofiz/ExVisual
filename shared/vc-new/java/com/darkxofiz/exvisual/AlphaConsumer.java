package com.darkxofiz.exvisual;

import com.mojang.blaze3d.vertex.VertexConsumer;

/** Her köşenin alfa değerini çarpar (1.21+). */
public final class AlphaConsumer implements VertexConsumer {
    private final VertexConsumer d;
    private final float alpha;

    public AlphaConsumer(VertexConsumer delegate, float alpha) {
        this.d = delegate;
        this.alpha = alpha;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        d.addVertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        d.setColor(r, g, b, Math.round(a * alpha));
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        d.setUv(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        d.setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        d.setUv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        d.setNormal(x, y, z);
        return this;
    }
}
