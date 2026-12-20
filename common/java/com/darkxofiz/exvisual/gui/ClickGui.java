package com.darkxofiz.exvisual.gui;

import com.darkxofiz.exvisual.Bridge;
import com.darkxofiz.exvisual.Config;
import com.darkxofiz.exvisual.Shapes;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Yılbaşı temalı ClickGUI: her özellik ayrı panelde. */
public final class ClickGui {
    private static final int PANEL_W = 152;
    private static final int HEADER = 20;
    private static final int DESIGN_W = PANEL_W * 5 + 8 * 6;
    private static final int DESIGN_H = 380;
    private static final String[] ARM_MODES = {"Normal", "Düz", "İleri", "Eski", "Sağa-Sola"};

    private final List<Panel> panels = new ArrayList<>();
    private final float[][] flakes = new float[40][4];
    private long lastFrame = System.currentTimeMillis();
    private float scale = 1f;
    private int designW = DESIGN_W;

    private Widgets.Row activeRow;
    private Panel activeRowPanel;
    private Panel dragging;
    private double grabX, grabY, pressX, pressY;

    private static final class Panel {
        final int id;
        final String title;
        final List<Widgets.Row> rows = new ArrayList<>();
        int x, y;

        Panel(int id, String title) {
            this.id = id;
            this.title = title;
        }

        int height() {
            if (Config.get().panelClosed[id]) return HEADER;
            int h = HEADER + 3;
            for (Widgets.Row row : rows) h += row.height();
            return h;
        }
    }

    public ClickGui() {
        Random random = new Random();
        for (float[] f : flakes) {
            f[0] = random.nextFloat();
            f[1] = random.nextFloat();
            f[2] = 0.03f + random.nextFloat() * 0.07f;
            f[3] = 1 + random.nextInt(2);
        }
        Config c = Config.get();

        Panel items = add("Eşyalar");
        items.rows.add(new Widgets.Toggle("Boyut Ayarı", () -> c.itemScaleOn, v -> c.itemScaleOn = v));
        items.rows.add(new Widgets.Slider("Boyut", 0.1f, 5f, () -> c.itemScale, v -> c.itemScale = v));
        if (Bridge.ITEM_ALPHA) {
            items.rows.add(new Widgets.Toggle("Şeffaf Eşya", () -> c.itemAlphaOn, v -> c.itemAlphaOn = v));
            items.rows.add(new Widgets.Slider("Görünürlük", 0.15f, 1f, () -> c.itemAlpha, v -> c.itemAlpha = v));
        }

        Panel board = add("Scoreboard");
        board.rows.add(new Widgets.Toggle("Özel Konum", () -> c.scoreboardOn, v -> c.scoreboardOn = v));
        board.rows.add(new Widgets.Button("Taşı (sürükle)", () -> {
            c.scoreboardOn = true;
            Bridge.openEditor();
        }));
        board.rows.add(new Widgets.Button("Eski Yerine Al", () -> {
            c.sbX = 0;
            c.sbY = 0;
        }));

        Panel sky = add("Gökyüzü");
        sky.rows.add(new Widgets.Toggle("Hava Rengi", () -> c.skyOn, v -> c.skyOn = v));
        sky.rows.add(new Widgets.ColorRow("Hava", () -> c.sky));
        sky.rows.add(new Widgets.Toggle("Sis Rengi", () -> c.fogOn, v -> c.fogOn = v));
        sky.rows.add(new Widgets.ColorRow("Sis", () -> c.fog));
        sky.rows.add(new Widgets.Toggle("Bulut Rengi", () -> c.cloudOn, v -> c.cloudOn = v));
        sky.rows.add(new Widgets.ColorRow("Bulut", () -> c.cloud));

        Panel jump = add("Zıplama");
        jump.rows.add(new Widgets.Toggle("Açık", () -> c.jumpOn, v -> c.jumpOn = v));
        jump.rows.add(new Widgets.Mode("Şekil", Shapes.NAMES, () -> c.jumpShape, v -> c.jumpShape = v));
        jump.rows.add(new Widgets.ColorRow("Renk", () -> c.jumpColor));
        jump.rows.add(new Widgets.Toggle("Gökkuşağı", () -> c.jumpRainbow, v -> c.jumpRainbow = v));
        jump.rows.add(new Widgets.Toggle("Büyüsün", () -> c.jumpGrow, v -> c.jumpGrow = v));
        jump.rows.add(new Widgets.Slider("Boyut", 0.3f, 3f, () -> c.jumpSize, v -> c.jumpSize = v));
        jump.rows.add(new Widgets.Slider("Süre (sn)", 0.3f, 4f, () -> c.jumpTime, v -> c.jumpTime = v));

        Panel trail = add("Arka İz");
        trail.rows.add(new Widgets.Toggle("Açık", () -> c.trailOn, v -> c.trailOn = v));
        trail.rows.add(new Widgets.ColorRow("Renk", () -> c.trailColor));
        trail.rows.add(new Widgets.Toggle("Gökkuşağı", () -> c.trailRainbow, v -> c.trailRainbow = v));
        trail.rows.add(new Widgets.Slider("Kalınlık", 0.3f, 2f, () -> c.trailThickness, v -> c.trailThickness = v));
        trail.rows.add(new Widgets.Slider("Çizgi Yeri", 0f, 1.8f, () -> c.trailLevel, v -> c.trailLevel = v));
        trail.rows.add(new Widgets.Slider("Aşağı Uzat", 0f, 1.8f, () -> c.trailHeight, v -> c.trailHeight = v));
        trail.rows.add(new Widgets.Slider("Süre (sn)", 0.3f, 5f, () -> c.trailTime, v -> c.trailTime = v));

        Panel pvp = add("PvP Şeffaflık");
        pvp.rows.add(new Widgets.Toggle("Rakibin İçinde", () -> c.fadeOn, v -> c.fadeOn = v));
        pvp.rows.add(new Widgets.Toggle("Parçalanma", () -> c.goreOn, v -> c.goreOn = v));

        if (Bridge.HITBOX) {
            Panel hit = add("Hitbox");
            hit.rows.add(new Widgets.Toggle("Açık", () -> c.hitboxOn, v -> c.hitboxOn = v));
            hit.rows.add(new Widgets.ColorRow("Renk", () -> c.hitboxColor));
            hit.rows.add(new Widgets.Toggle("Gökkuşağı", () -> c.hitboxRainbow, v -> c.hitboxRainbow = v));
        }

        if (Bridge.TARGET) {
            Panel target = add("Hedef");
            target.rows.add(new Widgets.Toggle("Açık", () -> c.targetOn, v -> c.targetOn = v));
            target.rows.add(new Widgets.Mode("Stil", Shapes.TARGET_STYLES, () -> c.targetStyle, v -> c.targetStyle = v));
            target.rows.add(new Widgets.ColorRow("Renk", () -> c.targetColor));
            target.rows.add(new Widgets.Toggle("Gökkuşağı", () -> c.targetRainbow, v -> c.targetRainbow = v));
            target.rows.add(new Widgets.Slider("Boyut", 0.5f, 2f, () -> c.targetSize, v -> c.targetSize = v));
            target.rows.add(new Widgets.Slider("Hız", 0.2f, 3f, () -> c.targetSpeed, v -> c.targetSpeed = v));
            target.rows.add(new Widgets.Slider("Kalma (sn)", 0.5f, 6f, () -> c.targetHold, v -> c.targetHold = v));
            target.rows.add(new Widgets.Toggle("Herkes", () -> c.targetAll, v -> c.targetAll = v));
        }

        Panel walk = add("Old Walking");
        walk.rows.add(new Widgets.Mode("Kollar", ARM_MODES, () -> c.armMode, v -> c.armMode = v));
        walk.rows.add(new Widgets.Slider("Güç", 0.2f, 2f, () -> c.armPower, v -> c.armPower = v));
        if (Bridge.ARM_OWNER_FILTER) {
            walk.rows.add(new Widgets.Toggle("Herkese", () -> c.armEveryone, v -> c.armEveryone = v));
        }

        Panel menu = add("Menü");
        menu.rows.add(new Widgets.Toggle("Kar Yağışı", () -> c.snow, v -> c.snow = v));
        menu.rows.add(new Widgets.Slider("Panel", 0.3f, 1f, () -> c.menuPanel, v -> c.menuPanel = v));
        menu.rows.add(new Widgets.Button("Panelleri Diz", () -> {
            for (int i = 0; i < c.panelMoved.length; i++) {
                c.panelMoved[i] = false;
                c.panelClosed[i] = false;
            }
        }));
    }

    private Panel add(String title) {
        Panel panel = new Panel(panels.size(), title);
        panels.add(panel);
        return panel;
    }

    private void layout(int sw, int sh) {
        scale = Math.min(1f, Math.min(sw / (float) DESIGN_W, sh / (float) DESIGN_H));
        designW = (int) (sw / scale);
        Config c = Config.get();
        int left = (designW - DESIGN_W) / 2 + 8;
        for (Panel p : panels) {
            if (c.panelMoved[p.id]) {
                p.x = Math.max(0, Math.min(designW - PANEL_W, c.panelX[p.id]));
                p.y = Math.max(0, Math.min((int) (sh / scale) - HEADER, c.panelY[p.id]));
            } else {
                p.x = left + (p.id % 5) * (PANEL_W + 8);
                p.y = 26 + (p.id / 5) * 148;
            }
        }
    }

    public void render(Draw d, int sw, int sh) {
        Config c = Config.get();
        layout(sw, sh);

        // Düz siyah arka plan
        d.fill(0, 0, sw, sh, 0xFF000000);

        long now = System.currentTimeMillis();
        float delta = Math.min(0.1f, (now - lastFrame) / 1000f);
        lastFrame = now;
        if (c.snow) {
            for (float[] f : flakes) {
                f[1] = (f[1] + f[2] * delta * 2) % 1f;
                int x = (int) ((f[0] + Math.sin(f[1] * 12 + f[0] * 30) * 0.01) * sw);
                int y = (int) (f[1] * sh);
                d.fill(x, y, x + (int) f[3], y + (int) f[3], 0xCCFFFFFF);
            }
        }

        d.push(scale);
        String title = "★ ExVisual ★  Mutlu Yıllar!";
        int tw = d.width(title);
        Widgets.round(d, (designW - tw) / 2 - 10, 5, (designW + tw) / 2 + 10, 21, 0xDD8E1220);
        d.text(title, (designW - tw) / 2, 9, 0xFFFFD66B);

        int alpha = (int) (c.menuPanel * 255) << 24;
        for (Panel p : panels) {
            int h = p.height();
            Widgets.round(d, p.x - 1, p.y - 1, p.x + PANEL_W + 1, p.y + h + 1, 0xCCD4A13D);
            Widgets.round(d, p.x, p.y, p.x + PANEL_W, p.y + h, alpha | 0x14060A);
            // Şeker bastonu şeridi
            for (int i = 4; i < PANEL_W - 4; i += 8) {
                d.fill(p.x + i, p.y + 1, p.x + Math.min(i + 4, PANEL_W - 4), p.y + 3, 0xFFE23B45);
                d.fill(p.x + Math.min(i + 4, PANEL_W - 4), p.y + 1, p.x + Math.min(i + 8, PANEL_W - 4), p.y + 3, 0xFFFFFFFF);
            }
            String name = "❄ " + p.title;
            d.text(name, p.x + (PANEL_W - d.width(name)) / 2, p.y + 8, 0xFFFFD66B);
            if (c.panelClosed[p.id]) continue;
            int y = p.y + HEADER;
            for (Widgets.Row row : p.rows) {
                row.draw(d, p.x, y, PANEL_W);
                y += row.height();
            }
        }
        d.pop();
    }

    public void mouseDown(double screenX, double screenY) {
        double mx = screenX / scale, my = screenY / scale;
        for (int i = panels.size() - 1; i >= 0; i--) {
            Panel p = panels.get(i);
            if (mx < p.x || mx > p.x + PANEL_W || my < p.y || my > p.y + p.height()) continue;
            panels.remove(i);
            panels.add(p); // öne getir
            if (my < p.y + HEADER) {
                dragging = p;
                grabX = mx - p.x;
                grabY = my - p.y;
                pressX = mx;
                pressY = my;
                return;
            }
            int y = p.y + HEADER;
            for (Widgets.Row row : p.rows) {
                if (my >= y && my < y + row.height()) {
                    if (row.click(mx, my, p.x, y, PANEL_W)) {
                        activeRow = row;
                        activeRowPanel = p;
                    }
                    return;
                }
                y += row.height();
            }
            return;
        }
    }

    public void mouseDrag(double screenX, double screenY) {
        double mx = screenX / scale, my = screenY / scale;
        if (activeRow != null) {
            activeRow.drag(mx, activeRowPanel.x, PANEL_W);
        } else if (dragging != null && Math.hypot(mx - pressX, my - pressY) > 3) {
            Config c = Config.get();
            c.panelMoved[dragging.id] = true;
            c.panelX[dragging.id] = (int) (mx - grabX);
            c.panelY[dragging.id] = (int) (my - grabY);
        }
    }

    public void mouseUp(double screenX, double screenY) {
        double mx = screenX / scale, my = screenY / scale;
        // Başlığa dokunup bırakmak paneli açar/kapatır
        if (dragging != null && Math.hypot(mx - pressX, my - pressY) <= 3) {
            Config c = Config.get();
            c.panelClosed[dragging.id] = !c.panelClosed[dragging.id];
        }
        dragging = null;
        activeRow = null;
    }
}
