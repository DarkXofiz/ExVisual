package com.darkxofiz.exvisual;

import org.lwjgl.glfw.GLFW;
import net.minecraft.client.Minecraft;

/** Her karede tuşu kontrol eder, her tick'te efektleri çalıştırır. */
public final class Hooks {
    private static boolean wasDown;

    private Hooks() {
    }

    public static void frame() {
        long window = GLFW.glfwGetCurrentContext();
        if (window == 0L) return;
        boolean down = GLFW.glfwGetKey(window, ExVisual.MENU_KEY) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (down && !wasDown) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen == null && mc.level != null) {
                mc.setScreen(Bridge.newGui());
            } else if (Bridge.isGui(mc.screen)) {
                mc.setScreen(null);
            }
        }
        wasDown = down;
    }

    public static void tick() {
        try {
            Effects.tick();
        } catch (Throwable t) {
            System.err.println("[ExVisual] Efekt hatasi: " + t);
        }
        try {
            Target.tick();
        } catch (Throwable t) {
            System.err.println("[ExVisual] Hedef hatasi: " + t);
        }
        try {
            Gore.tick();
        } catch (Throwable t) {
            System.err.println("[ExVisual] Gore hatasi: " + t);
        }
    }
}
