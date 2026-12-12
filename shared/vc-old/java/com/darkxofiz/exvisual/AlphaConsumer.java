package com.darkxofiz.exvisual;

import com.mojang.blaze3d.vertex.VertexConsumer;

/** Her köşenin alfa değerini çarpar (1.20.1). */
public final class AlphaConsumer implements VertexConsumer {
    private final VertexConsumer d;
    private final float alpha;

    public AlphaConsumer(VertexConsumer delegate, float alpha) {
        this.d = delegate;
        this.alpha = alpha;
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        d.vertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer color(int r, int g, int b, int a) {
        d.color(r, g, b, Math.round(a * alpha));
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        d.uv(u, v);
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        d.overlayCoords(u, v);
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        d.uv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        d.normal(x, y, z);
        return this;
    }

    @Override
    public void endVertex() {
        d.endVertex();
    }

    @Override
    public void defaultColor(int r, int g, int b, int a) {
        d.defaultColor(r, g, b, Math.round(a * alpha));
    }

    @Override
    public void unsetDefaultColor() {
        d.unsetDefaultColor();
    }
}
