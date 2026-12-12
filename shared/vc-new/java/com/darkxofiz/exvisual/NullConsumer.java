package com.darkxofiz.exvisual;

import com.mojang.blaze3d.vertex.VertexConsumer;

/** Hiçbir şey çizmez (1.21+). */
public final class NullConsumer implements VertexConsumer {
    public static final NullConsumer INSTANCE = new NullConsumer();

    private NullConsumer() {
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        return this;
    }
}
