package com.darkxofiz.exvisual;

import com.darkxofiz.exvisual.gui.ScoreboardEditor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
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
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) editor.mouseDown(event.x(), event.y());
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (event.button() == 0) editor.mouseDrag(event.x(), event.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0) editor.mouseUp();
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
