package dev.timorousshadow.steelfront.client.arcade;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Theme;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class Stockpile extends Game {
    private static final int COLS = 7, HIGH = 5, LIMIT = 14;
    private static final float S = 21, LEFT = (W - COLS * S) / 2, BED = 158;
    private static final int[] TINT = {0, 0xFF6FA8DC, 0xFF25B86A, 0xFFFFC43D, 0xFFFF8A3D, 0xFFF03A28};
    private final int[][] bed = new int[COLS][HIGH];
    private final int[] tall = new int[COLS];
    private int weight = 2, next = 3, loaded, balance;
    private float crane, drop = -1, tilt;
    private int column;

    private int column() {
        return Math.max(0, Math.min(COLS - 1, Math.round((float) (Math.sin(crane) * 0.5 + 0.5) * (COLS - 1))));
    }

    private void release() {
        if (drop < 0) {
            column = column();
            drop = 34;
        }
    }

    @Override
    public void click(float mx, float my, int button) {
        release();
    }

    @Override
    public void key(int key) {
        if (key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER) {
            release();
        }
    }

    @Override
    public void step(float dt) {
        tilt += (balance / (float) LIMIT * 9 - tilt) * Math.min(1, dt * 6);
        if (drop < 0) {
            crane += dt * (1.3f + level * 0.22f);
            return;
        }
        drop += dt * 330;
        if (drop < BED - (tall[column] + 1) * S) {
            return;
        }
        drop = -1;
        if (tall[column] >= HIGH) {
            end("The stack was too high");
            return;
        }
        bed[column][tall[column]++] = weight;
        balance += weight * (column - COLS / 2);
        loaded++;
        score += weight * 5 * level;
        weight = next;
        next = 1 + random.nextInt(5);
        if (Math.abs(balance) > LIMIT) {
            end("The truck tipped over");
        } else if (loaded == 20) {
            score += (LIMIT + 1 - Math.abs(balance)) * 20 * level;
            level++;
            loaded = balance = 0;
            for (int i = 0; i < COLS; i++) {
                tall[i] = 0;
            }
        }
    }

    @Override
    public String status() {
        return "Truck " + level + "   Load " + loaded + " of 20   Balance " + (balance == 0 ? "level" : Math.abs(balance) + (balance < 0 ? " left" : " right"));
    }

    private static void crate(GuiGraphics g, float x, float y, int weight) {
        Draw.rect(g, x + 0.6f, y + 0.6f, S - 1.2f, S - 1.2f, Draw.mix(TINT[weight], 0xFF000000, 0.35f));
        Draw.rect(g, x + 2.4f, y + 2.4f, S - 4.8f, S - 4.8f, TINT[weight]);
        Draw.centre(g, Draw.Face.PIXEL, "" + weight, x + S / 2, y + S / 2 - Draw.half(Draw.Face.PIXEL, 9), 9, 0xFF16171B);
    }

    @Override
    public void draw(GuiGraphics g, float x, float y, float mx, float my) {
        Draw.vertical(g, x, y, W, H, 0xFF2B3240, 0xFF171A21);
        Draw.rect(g, x, y + 188, W, 20, 0xFF33343C);
        Draw.rect(g, x + 20, y + 14, W - 40, 4, 0xFFE0A21E);
        int at = drop < 0 ? column() : column;
        float cx = x + LEFT + at * S;
        Draw.rect(g, cx + S / 2 - 6, y + 11, 12, 10, 0xFFB57F12);
        Draw.rect(g, cx + S / 2 - 0.6f, y + 21, 1.2f, 13, 0xFFB9B8C4);
        if (drop < 0) {
            Draw.rect(g, cx + S / 2 - 0.4f, y + 55, 0.8f, BED - 55 - tall[at] * S, 0x40FFFFFF);
        }
        crate(g, cx, y + (drop < 0 ? 34 : drop), weight);
        Draw.text(g, Draw.Face.PIXEL, "Next", x + 8, y + 30, 6.6f, Theme.MUTED);
        crate(g, x + 8, y + 40, next);
        g.pose().pushPose();
        g.pose().translate(x + W / 2, y + BED + 12, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(tilt));
        g.pose().translate(-W / 2, -BED - 12, 0);
        for (int c = 0; c < COLS; c++) {
            for (int r = 0; r < tall[c]; r++) {
                crate(g, LEFT + c * S, BED - (r + 1) * S, bed[c][r]);
            }
        }
        Draw.rect(g, LEFT - 5, BED, COLS * S + 10, 6, 0xFF47592F);
        Draw.rect(g, LEFT + COLS * S + 5, BED - 16, 24, 28, 0xFF556B3F);
        Draw.rect(g, LEFT + COLS * S + 15, BED - 12, 11, 10, 0xFFBFE3F2);
        g.pose().popPose();
        for (float wheel : new float[]{0.14f, 0.32f, 0.82f, 1.06f}) {
            Draw.disc(g, x + LEFT + COLS * S * wheel, y + BED + 21, 10, 0xFF111216);
            Draw.disc(g, x + LEFT + COLS * S * wheel, y + BED + 21, 4, 0xFF5B5A67);
        }
        Draw.rect(g, x + W / 2 - 60, y + 196, 120, 4, 0xFF111216);
        Draw.rect(g, x + W / 2 - 0.5f, y + 194, 1, 8, Theme.WHITE);
        Draw.diamond(g, x + W / 2 + Math.max(-60, Math.min(60, balance * 60f / LIMIT)), y + 198, 4, Math.abs(balance) > LIMIT * 0.7f ? Theme.RED : Theme.GREEN);
    }
}
