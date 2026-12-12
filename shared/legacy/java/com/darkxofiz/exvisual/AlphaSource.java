package com.darkxofiz.exvisual;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;

import java.util.function.DoubleSupplier;

/** Çizilen her şeyi yarı saydam yapar. */
public final class AlphaSource implements MultiBufferSource {
    private final MultiBufferSource delegate;
    private final DoubleSupplier alpha;
    private final boolean convertItems;
    private final boolean hideArmor;

    public AlphaSource(MultiBufferSource delegate, DoubleSupplier alpha, boolean convertItems, boolean hideArmor) {
        this.delegate = delegate;
        this.alpha = alpha;
        this.convertItems = convertItems;
        this.hideArmor = hideArmor;
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        float a = (float) alpha.getAsDouble();
        if (a >= 0.999f) return delegate.getBuffer(type);
        String name = type.toString();
        if (hideArmor && name.contains("armor")) return NullConsumer.INSTANCE;
        RenderType use = type;
        if (convertItems && !name.contains("glint") && !name.contains("foil")) {
            use = Sheets.translucentItemSheet();
        }
        return new AlphaConsumer(delegate.getBuffer(use), a);
    }
}
