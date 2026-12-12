package com.darkxofiz.exvisual;

import com.darkxofiz.exvisual.gui.ClickGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClickGuiScreen extends Screen {
    private final ClickGui gui = new ClickGui();

    public ClickGuiScreen() {
        super(Component.literal("ExVisual"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        gui.render(new GuiDraw(g, Minecraft.getInstance().font), width, height);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0) gui.mouseDown(x, y);
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button == 0) gui.mouseDrag(x, y);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (button == 0) gui.mouseUp(x, y);
        return true;
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
