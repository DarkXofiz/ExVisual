package com.darkxofiz.exvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/** Hedef seçimi: nişan aldığın oyuncu, bıraktıktan sonra ayarlanan süre kadar işaretli kalır. */
public final class Target {
    public static final class Mark {
        public final Player player;
        /** Belirme animasyonu ölçeği (0 -> 1, hafif taşar). */
        public final float appear;
        public final float alpha;

        Mark(Player player, float appear, float alpha) {
            this.player = player;
            this.appear = appear;
            this.alpha = alpha;
        }
    }

    private static Player current;
    private static int tick;
    private static int acquired;
    private static int lastSeen;

    private Target() {
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        Config c = Config.get();
        if (mc.player == null || mc.level == null || !c.targetOn) {
            current = null;
            return;
        }
        tick++;
        Entity looked = mc.crosshairPickEntity;
        if (looked instanceof Player p && p != mc.player && !p.isRemoved() && !p.isSpectator()) {
            if (p != current) {
                current = p;
                acquired = tick;
            }
            lastSeen = tick;
        }
        if (current != null && (current.isRemoved() || current.isDeadOrDying()
                || tick - lastSeen > Math.round(c.targetHold * 20f))) {
            current = null;
        }
    }

    private static float easeOutBack(float t) {
        t = Math.max(0f, Math.min(1f, t));
        float c1 = 1.70158f, c3 = c1 + 1f;
        float u = t - 1f;
        return 1f + c3 * u * u * u + c1 * u * u;
    }

    public static List<Mark> marks(float partial) {
        List<Mark> out = new ArrayList<>();
        Minecraft mc = Minecraft.getInstance();
        Config c = Config.get();
        if (!c.targetOn || mc.player == null || mc.level == null) return out;

        if (c.targetAll) {
            for (Player p : mc.level.players()) {
                if (p == mc.player || p.isRemoved() || p.isDeadOrDying() || Gore.hidden(p)) continue;
                if (p.distanceToSqr(mc.player) > 576.0) continue;
                out.add(new Mark(p, 1f, 1f));
            }
            return out;
        }
        if (current != null && !Gore.hidden(current)) {
            float appear = easeOutBack((tick - acquired + partial) / 5f);
            int hold = Math.round(c.targetHold * 20f);
            float remaining = hold - (tick - lastSeen) - partial;
            float alpha = Math.max(0f, Math.min(1f, remaining / 10f));
            out.add(new Mark(current, appear, alpha));
        }
        return out;
    }
}
