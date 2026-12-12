package com.darkxofiz.exvisual.gui;

import com.darkxofiz.exvisual.Config;

/** Scoreboard'u sürükleyerek taşıma ekranı. */
public final class ScoreboardEditor {
    private static final int W = 100;
    private static final int H = 100;
    private int sw, sh;
    private boolean dragging;
    private double lastX, lastY;

    private int boxX() {
        return sw - W - 2 + Math.round(Config.get().sbX * sw);
    }

    private int boxY() {
        return sh / 2 - H / 2 + Math.round(Config.get().sbY * sh);
    }

    public void render(Draw d, int screenW, int screenH) {
        sw = screenW;
        sh = screenH;
        int x = boxX(), y = boxY();
        d.fill(x, y, x + W, y + H, 0x44FFD66B);
        d.fill(x, y, x + W, y + 1, 0xFFFFD66B);
        d.fill(x, y + H - 1, x + W, y + H, 0xFFFFD66B);
        d.fill(x, y, x + 1, y + H, 0xFFFFD66B);
        d.fill(x + W - 1, y, x + W, y + H, 0xFFFFD66B);
        d.text("Scoreboard", x + (W - d.width("Scoreboard")) / 2, y + 4, 0xFFFFFFFF);
        String help = "Kutuyu sürükle - bitince ESC veya ~";
        d.text(help, (sw - d.width(help)) / 2, 8, 0xFFFFFFFF);
    }

    public void mouseDown(double mx, double my) {
        dragging = mx >= boxX() && mx <= boxX() + W && my >= boxY() && my <= boxY() + H;
        lastX = mx;
        lastY = my;
    }

    public void mouseDrag(double mx, double my) {
        if (!dragging || sw == 0 || sh == 0) return;
        Config c = Config.get();
        c.sbX += (float) ((mx - lastX) / sw);
        c.sbY += (float) ((my - lastY) / sh);
        // Ekran dışına çıkmasın
        float minX = -(sw - W - 2) / (float) sw;
        float maxY = (sh / 2f - H / 2f) / sh;
        c.sbX = Math.max(minX, Math.min(0f, c.sbX));
        c.sbY = Math.max(-maxY, Math.min(maxY, c.sbY));
        lastX = mx;
        lastY = my;
    }

    public void mouseUp() {
        dragging = false;
        Config.save();
    }
}
