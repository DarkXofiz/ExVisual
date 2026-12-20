package com.darkxofiz.exvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

/** 1.21.11'e özel köprü. */
public final class Bridge {
    /** Bu sürümde eşya şeffaflığı yok (çizim sistemi değişti). */
    /** Bu sürümde düz çizgi çizilemiyor, seyrek partikül kullanılır. */
    public static final boolean TRAIL_RIBBON = false;
    public static final boolean HITBOX = false;
    /** Bu sürümde parçalanma eşya parçalarıyla yapılır. */
    public static final boolean TARGET = false;
    public static final boolean RAGDOLL = false;
    public static final boolean ITEM_ALPHA = false;
    /** Bu sürümde kol animasyonu herkese uygulanır. */
    public static final boolean ARM_OWNER_FILTER = false;
    static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("exvisual", "textures/gui/background.png");

    private Bridge() {
    }

    public static ParticleOptions dust(int rgb, float size) {
        return new DustParticleOptions(rgb, size);
    }

    public static boolean onGround(Entity entity) {
        return entity.onGround();
    }

    public static Screen newGui() {
        return new ClickGuiScreen();
    }

    public static boolean isGui(Screen screen) {
        return screen instanceof ClickGuiScreen;
    }

    public static void openEditor() {
        Minecraft.getInstance().setScreen(new ScoreboardEditorScreen());
    }

    public static void addEntity(ClientLevel level, Entity entity) {
        level.addEntity(entity);
    }

    public static void spawnRagdoll(ClientLevel level, AbstractClientPlayer victim) {
    }

    public static void tickRagdoll(ClientLevel level) {
    }

    public static void clearRagdoll() {
    }
}
