package com.darkxofiz.exvisual;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();

    // 1-2: Yere düşen eşyalar
    public boolean itemScaleOn = false;
    public float itemScale = 1.5f;
    public boolean itemAlphaOn = false;
    public float itemAlpha = 0.5f;

    // 3: Scoreboard (ekran oranı olarak kaydırma)
    public boolean scoreboardOn = false;
    public float sbX = 0f;
    public float sbY = 0f;

    // 4: Gökyüzü, sis, bulut
    public boolean skyOn = false;
    public Col sky = new Col(0.75f, 0.6f, 0.9f);
    public boolean fogOn = false;
    public Col fog = new Col(0.85f, 0.45f, 0.9f);
    public boolean cloudOn = false;
    public Col cloud = new Col(0.0f, 0.35f, 1.0f);

    // 5: Zıplama şekli
    public boolean jumpOn = false;
    public int jumpShape = 0;
    public Col jumpColor = new Col(0.0f, 0.9f, 1.0f);
    public boolean jumpRainbow = false;
    public boolean jumpGrow = true;
    public float jumpSize = 1.0f;
    public float jumpTime = 1.0f;

    // 6: Yürüme izi
    public boolean trailOn = false;
    public Col trailColor = new Col(0.33f, 0.9f, 1.0f);
    public boolean trailRainbow = false;
    public float trailThickness = 0.8f;
    public float trailHeight = 0.0f;
    public float trailLevel = 0.8f;
    public float trailTime = 1.5f;

    // 9: İç içe girince rakip şeffaflığı (kaydırıcı yok, sabit)
    public boolean fadeOn = false;

    // Hitbox
    public boolean hitboxOn = true;
    public Col hitboxColor = new Col(0.5f, 1.0f, 1.0f);
    public boolean hitboxRainbow = false;

    // Hedef işareti (rakibin üstündeki animasyonlu şekil)
    public boolean targetOn = true;
    public int targetStyle = 0;
    public Col targetColor = new Col(0.36f, 0.85f, 1.0f);
    public boolean targetRainbow = false;
    public float targetSize = 1.0f;
    public float targetSpeed = 1.0f;
    public float targetHold = 3.0f;
    public boolean targetAll = false;

    // Öldürünce parçalanma
    public boolean goreOn = true;

    // 10: Kol animasyonu (0 Normal, 1 Düz, 2 İleri, 3 Eski, 4 Sağa-Sola)
    public int armMode = 0;
    public float armPower = 1.0f;
    public boolean armEveryone = false;

    // 7-8: Menü
    public boolean snow = true;
    public float menuBackground = 0.92f;
    public float menuPanel = 0.80f;
    public int[] panelX = new int[16];
    public int[] panelY = new int[16];
    public boolean[] panelMoved = new boolean[16];
    public boolean[] panelClosed = new boolean[16];

    private void fix() {
        panelX = java.util.Arrays.copyOf(panelX, 16);
        panelY = java.util.Arrays.copyOf(panelY, 16);
        panelMoved = java.util.Arrays.copyOf(panelMoved, 16);
        panelClosed = java.util.Arrays.copyOf(panelClosed, 16);
        if (hitboxColor == null) hitboxColor = new Col(0.5f, 1.0f, 1.0f);
        if (targetColor == null) targetColor = new Col(0.36f, 0.85f, 1.0f);
    }

    public static Config get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("exvisual.json");
    }

    public static void load() {
        try {
            if (!Files.exists(file())) return;
            try (Reader reader = Files.newBufferedReader(file(), StandardCharsets.UTF_8)) {
                Config loaded = GSON.fromJson(reader, Config.class);
                if (loaded != null) {
                    loaded.fix();
                    instance = loaded;
                }
            }
        } catch (Exception e) {
            System.err.println("[ExVisual] Ayarlar okunamadi: " + e);
        }
    }

    public static void save() {
        try (Writer writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            GSON.toJson(instance, writer);
        } catch (Exception e) {
            System.err.println("[ExVisual] Ayarlar kaydedilemedi: " + e);
        }
    }
}
