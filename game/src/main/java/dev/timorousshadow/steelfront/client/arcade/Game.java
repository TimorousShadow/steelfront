package dev.timorousshadow.steelfront.client.arcade;

import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;

public abstract class Game {
    public static final float W = 312, H = 208;
    protected final Random random = new Random();
    public int score, level = 1;
    public boolean over;
    public String ending = "";

    public abstract void step(float dt);

    public abstract void draw(GuiGraphics g, float x, float y, float mx, float my);

    public abstract String status();

    public void click(float mx, float my, int button) {
    }

    public void key(int key) {
    }

    protected void end(String why) {
        over = true;
        ending = why;
    }
}
