package com.darkxofiz.exvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Mixin'lerin kullandığı ortak hesaplar. */
public final class Visuals {
    /** Rakibin içine girince kullanılan sabit görünürlük. */
    public static final float FADE_ALPHA = 0.5f;

    /** Şu an çizilen oyuncunun saydamlığı (1 = normal). */
    public static float entityAlpha = 1f;
    /** 1.21.11: render state -> saydamlık / ölçek / gizle. */
    public static final Map<Object, Float> STATE_ALPHA = new WeakHashMap<>();
    public static final Map<Object, Float> STATE_SCALE = new WeakHashMap<>();
    public static final Set<Object> STATE_HIDE = Collections.newSetFromMap(new WeakHashMap<>());

    private Visuals() {
    }

    /** Rakibin hitbox'ına girdiysek saydamlık döndürür, yoksa 1. */
    public static float alphaFor(Entity other) {
        Config c = Config.get();
        Entity self = Minecraft.getInstance().player;
        if (!c.fadeOn || self == null || other == self || !(other instanceof Player)) return 1f;
        if (self.getBoundingBox().inflate(0.05).intersects(other.getBoundingBox())) return FADE_ALPHA;
        return 1f;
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
