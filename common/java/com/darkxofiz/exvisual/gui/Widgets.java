package com.darkxofiz.exvisual.gui;

import com.darkxofiz.exvisual.Col;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Menü satırları. */
public final class Widgets {
    public static final int ROW = 17;

    private Widgets() {
    }

    public abstract static class Row {
        final String label;

        Row(String label) {
            this.label = label;
        }

        int height() {
            return ROW;
        }

        abstract void draw(Draw d, int x, int y, int w);

        /** @return true ise sürükleme bu satırda devam eder */
        abstract boolean click(double mx, double my, int x, int y, int w);

        void drag(double mx, int x, int w) {
        }

        void card(Draw d, int x, int y, int w, int h) {
            round(d, x + 4, y + 1, x + w - 4, y + h - 1, 0x66301018);
        }
    }

    static void round(Draw d, int x1, int y1, int x2, int y2, int argb) {
        d.fill(x1 + 2, y1, x2 - 2, y1 + 1, argb);
        d.fill(x1 + 1, y1 + 1, x2 - 1, y1 + 2, argb);
        d.fill(x1, y1 + 2, x2, y2 - 2, argb);
        d.fill(x1 + 1, y2 - 2, x2 - 1, y2 - 1, argb);
        d.fill(x1 + 2, y2 - 1, x2 - 2, y2, argb);
    }

    static float clamp(double v) {
        return (float) Math.max(0, Math.min(1, v));
    }

    public static final class Toggle extends Row {
        private final Supplier<Boolean> get;
        private final Consumer<Boolean> set;

        Toggle(String label, Supplier<Boolean> get, Consumer<Boolean> set) {
            super(label);
            this.get = get;
            this.set = set;
        }

        @Override
        void draw(Draw d, int x, int y, int w) {
            card(d, x, y, w, ROW);
            boolean on = get.get();
            d.text(label, x + 9, y + 5, on ? 0xFFFFFFFF : 0xFFC9B8B8);
            int sx = x + w - 32;
            round(d, sx, y + 4, sx + 22, y + 13, on ? 0xFF1F9D55 : 0xFF4A2A32);
            int knob = on ? sx + 13 : sx + 1;
            round(d, knob, y + 5, knob + 8, y + 12, 0xFFFFFFFF);
        }

        @Override
        boolean click(double mx, double my, int x, int y, int w) {
            set.accept(!get.get());
            return false;
        }
    }

    public static final class Slider extends Row {
        private final float min, max;
        private final Supplier<Float> get;
        private final Consumer<Float> set;

        Slider(String label, float min, float max, Supplier<Float> get, Consumer<Float> set) {
            super(label);
            this.min = min;
            this.max = max;
            this.get = get;
            this.set = set;
        }

        @Override
        void draw(Draw d, int x, int y, int w) {
            card(d, x, y, w, ROW);
            float t = clamp((get.get() - min) / (max - min));
            int x1 = x + 8, x2 = x + w - 8;
            d.fill(x1, y + 3, x1 + (int) ((x2 - x1) * t), y + 14, 0x99B3202E);
            d.fill(x1 + (int) ((x2 - x1) * t) - 1, y + 3, x1 + (int) ((x2 - x1) * t) + 1, y + 14, 0xFFFFD66B);
            String value = String.valueOf(Math.round(get.get() * 100) / 100f);
            d.text(label, x + 11, y + 5, 0xFFFFFFFF);
            d.text(value, x + w - 11 - d.width(value), y + 5, 0xFFFFD66B);
        }

        @Override
        boolean click(double mx, double my, int x, int y, int w) {
            drag(mx, x, w);
            return true;
        }

        @Override
        void drag(double mx, int x, int w) {
            set.accept(min + (max - min) * clamp((mx - x - 8) / (w - 16)));
        }
    }

    public static final class Mode extends Row {
        private final String[] names;
        private final Supplier<Integer> get;
        private final Consumer<Integer> set;

        Mode(String label, String[] names, Supplier<Integer> get, Consumer<Integer> set) {
            super(label);
            this.names = names;
            this.get = get;
            this.set = set;
        }

        @Override
        void draw(Draw d, int x, int y, int w) {
            card(d, x, y, w, ROW);
            String name = "< " + names[Math.floorMod(get.get(), names.length)] + " >";
            d.text(label, x + 9, y + 5, 0xFFFFFFFF);
            d.text(name, x + w - 9 - d.width(name), y + 5, 0xFFFFD66B);
        }

        @Override
        boolean click(double mx, double my, int x, int y, int w) {
            // Sol yarı: önceki, sağ yarı: sonraki
            int dir = mx < x + w / 2.0 ? -1 : 1;
            set.accept(Math.floorMod(get.get() + dir, names.length));
            return false;
        }
    }

    public static final class Button extends Row {
        private final Runnable action;

        Button(String label, Runnable action) {
            super(label);
            this.action = action;
        }

        @Override
        void draw(Draw d, int x, int y, int w) {
            round(d, x + 4, y + 1, x + w - 4, y + ROW - 1, 0xCC156B3A);
            d.text(label, x + (w - d.width(label)) / 2, y + 5, 0xFFFFFFFF);
        }

        @Override
        boolean click(double mx, double my, int x, int y, int w) {
            action.run();
            return false;
        }
    }

    /** Dokununca açılan renk seçici (ton, doygunluk, parlaklık). */
    public static final class ColorRow extends Row {
        private final Supplier<Col> get;
        private boolean open;
        private int channel;

        ColorRow(String label, Supplier<Col> get) {
            super(label);
            this.get = get;
        }

        @Override
        int height() {
            return open ? ROW + 36 : ROW;
        }

        @Override
        void draw(Draw d, int x, int y, int w) {
            card(d, x, y, w, height());
            Col col = get.get();
            d.text(label, x + 9, y + 5, 0xFFFFFFFF);
            round(d, x + w - 32, y + 3, x + w - 10, y + 14, 0xFF000000 | col.rgb());
            if (!open) return;
            int x1 = x + 8, x2 = x + w - 8;
            float[] values = {col.h, col.s, col.v};
            for (int c = 0; c < 3; c++) {
                int by = y + ROW + c * 12;
                for (int i = 0; i < 24; i++) {
                    float t = i / 23f;
                    int rgb = c == 0 ? Col.hsv(t, 1, 1) : c == 1 ? Col.hsv(col.h, t, 1) : Col.hsv(col.h, col.s, t);
                    d.fill(x1 + (x2 - x1) * i / 24, by, x1 + (x2 - x1) * (i + 1) / 24, by + 9, 0xFF000000 | rgb);
                }
                int mark = x1 + (int) ((x2 - x1 - 2) * values[c]);
                d.fill(mark, by - 1, mark + 2, by + 10, 0xFFFFFFFF);
            }
        }

        @Override
        boolean click(double mx, double my, int x, int y, int w) {
            if (my < y + ROW) {
                open = !open;
                return false;
            }
            channel = Math.max(0, Math.min(2, (int) ((my - y - ROW) / 12)));
            drag(mx, x, w);
            return true;
        }

        @Override
        void drag(double mx, int x, int w) {
            float t = clamp((mx - x - 8) / (w - 16));
            Col col = get.get();
            if (channel == 0) col.h = Math.min(t, 0.999f);
            else if (channel == 1) col.s = t;
            else col.v = t;
        }
    }
}
