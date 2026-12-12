package com.darkxofiz.exvisual.gui;

/** Sürümler arası farkı gizleyen çizim arayüzü. */
public interface Draw {
    void fill(int x1, int y1, int x2, int y2, int argb);

    void text(String text, int x, int y, int argb);

    int width(String text);

    /** Kedi arkaplanı: dokunun (u,v,rw,rh) bölgesi tüm ekrana. */
    void background(int screenW, int screenH, int u, int v, int rw, int rh, float alpha);

    void push(float scale);

    void pop();
}
