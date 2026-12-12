package com.darkxofiz.exvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.WeakHashMap;

/** Mixin'lerin kullandığı ortak hesaplar. */
public final class Visuals {
    /** Şu an çizilen oyuncunun saydamlığı (1 = normal). */
    public static float entityAlpha = 1f;
    /** 1.21.11: render state -> saydamlık. */
    public static final Map<Object, Float> STATE_ALPHA = new WeakHashMap<>();

    private Visuals() {
    }

    /** Verilen oyuncu bizim içimizdeyse saydamlık döndürür, değilse 1. */
    public static float alphaFor(Entity other) {
        Config c = Config.get();
        Entity self = Minecraft.getInstance().player;
        if (!c.fadeOn || self == null || other == self) return 1f;
        double dx = other.getX() - self.getX();
        double dz = other.getZ() - self.getZ();
        double dy = other.getY() - self.getY();
        if (Math.sqrt(dx * dx + dz * dz) > c.fadeDistance || Math.abs(dy) > 2.0) return 1f;
        return c.fadeAlpha;
    }

    public static float r(int rgb) {
        return ((rgb >> 16) & 255) / 255f;
    }

    public static float g(int rgb) {
        return ((rgb >> 8) & 255) / 255f;
    }

    public static float b(int rgb) {
        return (rgb & 255) / 255f;
    }
}
