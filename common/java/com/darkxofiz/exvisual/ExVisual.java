package com.darkxofiz.exvisual;

import net.fabricmc.api.ClientModInitializer;

public final class ExVisual implements ClientModInitializer {
    public static final String ID = "exvisual";
    /** ~ / ` tuşu (GLFW_KEY_GRAVE_ACCENT) */
    public static final int MENU_KEY = 96;

    @Override
    public void onInitializeClient() {
        Config.load();
    }
}
