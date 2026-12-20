package com.darkxofiz.exvisual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

/** 1.21 / 1.21.1'e özel köprü. */
public final class Bridge {
    public static final boolean TRAIL_RIBBON = true;
    public static final boolean HITBOX = true;
    public static final boolean TARGET = true;
    public static final boolean RAGDOLL = true;
    public static final boolean ITEM_ALPHA = true;
    public static final boolean ARM_OWNER_FILTER = true;
    static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath("exvisual", "textures/gui/background.png");

    private Bridge() {
    }

    public static ParticleOptions dust(int rgb, float size) {
        return new DustParticleOptions(new Vector3f(Visuals.r(rgb), Visuals.g(rgb), Visuals.b(rgb)), size);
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

    public static float partial() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    public static ResourceLocation skin(AbstractClientPlayer player) {
        return player.getSkin().texture();
    }

    public static void spawnRagdoll(ClientLevel level, AbstractClientPlayer victim) {
        Ragdoll.spawn(level, victim);
    }

    public static void tickRagdoll(ClientLevel level) {
        Ragdoll.tick(level);
    }

    public static void clearRagdoll() {
        Ragdoll.clear();
    }
}
