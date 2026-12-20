package com.darkxofiz.exvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Rakibi öldürünce vücut parçalanır: kemik, et, kan. Sadece görsel, sadece sende görünür. */
public final class Gore {
    private static final int STAY = 100;   // 5 sn
    private static final int FADE = 40;    // 2 sn'de yavaşça yok olur
    private static final Set<Integer> HIDDEN = new HashSet<>();
    private static final Set<Integer> HANDLED = new HashSet<>();
    private static final Map<Integer, Integer> BORN = new HashMap<>();
    private static final List<ItemEntity> LIST = new ArrayList<>();
    private static final Random RANDOM = new Random();
    private static int tick;
    private static int lastAttack = -1000;
    private static int nextId = -2_000_000;
    private static final Map<Integer, double[]> FUSES = new HashMap<>();
    private static int blastTick = -1000;
    private static double blastX, blastY, blastZ;
    /** Ragdoll okur: şu anki parçalanma patlamayla mı oldu? */
    public static boolean blastNow;
    public static double blastOx, blastOy, blastOz;

    private Gore() {
    }

    /** Parçalanan rakibin cesedi çizilmesin. */
    public static boolean hidden(Entity e) {
        return !HIDDEN.isEmpty() && HIDDEN.contains(e.getId());
    }

    /** Parçalar için çizim ölçeği (parça değilse 1). */
    public static float scale(Entity e) {
        Integer born = BORN.get(e.getId());
        if (born == null) return 1f;
        int age = tick - born;
        float s = 1.3f;
        if (age > STAY) s *= Math.max(0.02f, 1f - (age - STAY) / (float) FADE);
        return s;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            clear();
            return;
        }
        tick++;
        if (mc.options.keyAttack.isDown()) lastAttack = tick;
        if (Bridge.RAGDOLL) Bridge.tickRagdoll(mc.level);
        if (tick % 2 == 0) {
            try {
                trackBlasts(mc);
            } catch (Throwable ignored) {
            }
        }

        Iterator<ItemEntity> it = LIST.iterator();
        while (it.hasNext()) {
            ItemEntity e = it.next();
            Integer born = BORN.get(e.getId());
            if (born == null || tick - born >= STAY + FADE || e.isRemoved()) {
                e.discard();
                BORN.remove(e.getId());
                it.remove();
            }
        }

        if (!Config.get().goreOn) return;
        for (AbstractClientPlayer p : mc.level.players()) {
            if (p == mc.player) continue;
            int id = p.getId();
            if (!p.isDeadOrDying()) {
                HANDLED.remove(id);
                HIDDEN.remove(id);
                continue;
            }
            if (HANDLED.contains(id)) continue;
            // Son 3 saniyede vurduysam ve yakındaysa benim öldürmem say
            boolean mine = tick - lastAttack <= 60 && p.distanceToSqr(mc.player) <= 64.0;
            // Yakınında TNT / creeper patladıysa patlama öldürmüştür
            boolean blast = tick - blastTick <= 40 && p.distanceToSqr(blastX, blastY, blastZ) <= 14.0 * 14.0;
            if (!mine && !blast) continue;
            HANDLED.add(id);
            blastNow = blast;
            blastOx = blastX;
            blastOy = blastY;
            blastOz = blastZ;
            try {
                explode(mc.level, p);
            } finally {
                blastNow = false;
            }
        }
    }

    /** TNT / şişmiş creeper ortadan kalkınca patlama say. */
    private static void trackBlasts(Minecraft mc) {
        AABB box = mc.player.getBoundingBox().inflate(64.0);
        Set<Integer> seen = new HashSet<>();
        for (Entity e : mc.level.getEntities((Entity) null, box)) {
            boolean tnt = e instanceof PrimedTnt;
            boolean creeper = e instanceof Creeper c && c.getSwelling(1.0f) > 0.8f;
            if (!tnt && !creeper) continue;
            seen.add(e.getId());
            FUSES.put(e.getId(), new double[]{e.getX(), e.getY() + 0.5, e.getZ()});
        }
        Iterator<Map.Entry<Integer, double[]>> it = FUSES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, double[]> en = it.next();
            if (seen.contains(en.getKey())) continue;
            double[] pos = en.getValue();
            blastX = pos[0];
            blastY = pos[1];
            blastZ = pos[2];
            blastTick = tick;
            it.remove();
        }
    }

    private static void clear() {
        FUSES.clear();
        if (Bridge.RAGDOLL) Bridge.clearRagdoll();
        for (ItemEntity e : LIST) e.discard();
        LIST.clear();
        BORN.clear();
        HIDDEN.clear();
        HANDLED.clear();
    }

    private static void explode(ClientLevel level, AbstractClientPlayer victim) {
        double x = victim.getX(), y = victim.getY(), z = victim.getZ();
        HIDDEN.add(victim.getId());

        if (Bridge.RAGDOLL) {
            // Oyuncunun kendi modeli parçalara ayrılır (Physics Mod gibi)
            Bridge.spawnRagdoll(level, victim);
        } else {
            Item[] parts = {
                    Items.BONE, Items.BONE, Items.BONE, Items.BONE, Items.BONE,
                    Items.BEEF, Items.BEEF, Items.PORKCHOP, Items.PORKCHOP,
                    Items.ROTTEN_FLESH, Items.ROTTEN_FLESH, Items.SKELETON_SKULL
            };
            for (Item item : parts) {
                ItemEntity e = new ItemEntity(level, x, y + 0.9 + RANDOM.nextDouble() * 0.6, z, new ItemStack(item));
                double angle = RANDOM.nextDouble() * Math.PI * 2;
                double speed = 0.10 + RANDOM.nextDouble() * 0.28;
                e.setNeverPickUp();
                e.setDeltaMovement(Math.cos(angle) * speed, 0.25 + RANDOM.nextDouble() * 0.35, Math.sin(angle) * speed);
                e.setId(nextId--);
                Bridge.addEntity(level, e);
                BORN.put(e.getId(), tick);
                LIST.add(e);
            }

        }

        // Kan ve kemik kırıntıları fışkırır
        ParticleOptions blood = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState());
        ParticleOptions chips = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState());
        for (int i = 0; i < 50; i++) {
            level.addParticle(blood, x, y + 0.5 + RANDOM.nextDouble() * 1.2, z,
                    (RANDOM.nextDouble() - 0.5) * 0.6, RANDOM.nextDouble() * 0.5, (RANDOM.nextDouble() - 0.5) * 0.6);
        }
        for (int i = 0; i < 18; i++) {
            level.addParticle(chips, x, y + 0.8, z,
                    (RANDOM.nextDouble() - 0.5) * 0.5, RANDOM.nextDouble() * 0.45, (RANDOM.nextDouble() - 0.5) * 0.5);
        }
        // Yerde kan lekeleri (5 sn kalır)
        for (int i = 0; i < 30; i++) {
            double r = Math.sqrt(RANDOM.nextDouble()) * 1.8;
            double a = RANDOM.nextDouble() * Math.PI * 2;
            int shade = 0x60 + RANDOM.nextInt(0x50);
            Effects.spawn(shade << 16, 1.0f + RANDOM.nextFloat() * 0.8f,
                    x + Math.cos(a) * r, y + 0.03, z + Math.sin(a) * r, STAY + RANDOM.nextInt(20));
        }
    }
}
