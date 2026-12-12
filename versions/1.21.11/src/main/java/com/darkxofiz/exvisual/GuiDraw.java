package com.darkxofiz.exvisual;

import com.darkxofiz.exvisual.gui.Draw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;

final class GuiDraw implements Draw {
    private final GuiGraphics g;
    private final Font font;

    GuiDraw(GuiGraphics g, Font font) {
        this.g = g;
        this.font = font;
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        g.fill(x1, y1, x2, y2, argb);
    }

    @Override
    public void text(String text, int x, int y, int argb) {
        g.drawString(font, text, x, y, argb, true);
    }

    @Override
    public int width(String text) {
        return font.width(text);
    }

    @Override
    public void background(int sw, int sh, int u, int v, int rw, int rh, float alpha) {
        g.blit(RenderPipelines.GUI_TEXTURED, Bridge.BACKGROUND, 0, 0, (float) u, (float) v, sw, sh, rw, rh, 736, 736);
        int dark = Math.round((1f - alpha) * 255f);
        if (dark > 0) g.fill(0, 0, sw, sh, dark << 24);
        g.fill(0, 0, sw, sh, 0x30000000);
    }

    @Override
    public void push(float scale) {
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
    }

    @Override
    public void pop() {
        g.pose().popMatrix();
    }
}
