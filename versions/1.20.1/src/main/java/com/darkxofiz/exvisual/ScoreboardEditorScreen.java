package com.darkxofiz.exvisual;

import com.darkxofiz.exvisual.gui.ScoreboardEditor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ScoreboardEditorScreen extends Screen {
    private final ScoreboardEditor editor = new ScoreboardEditor();

    public ScoreboardEditorScreen() {
        super(Component.literal("ExVisual Scoreboard"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        editor.render(new GuiDraw(g, Minecraft.getInstance().font), width, height);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0) editor.mouseDown(x, y);
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button == 0) editor.mouseDrag(x, y);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (button == 0) editor.mouseUp();
        return true;
    }

    @Override
    public void onClose() {
        Config.save();
        Minecraft.getInstance().setScreen(new ClickGuiScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
