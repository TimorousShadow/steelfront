package dev.timorousshadow.steelfront.client.arcade;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

public final class Pipeworks extends Game {
    private static final int COLS = 10, ROWS = 7;
    private static final float S = 26, LEFT = (W - COLS * S) / 2, TOP = 13;
    private static final int[] DX = {0, 1, 0, -1}, DY = {-1, 0, 1, 0};
    private final int[] pipe = new int[COLS * ROWS];
    private final boolean[] wet = new boolean[COLS * ROWS];
    private int in, out, at, from;
    private float filled, delay;

    public Pipeworks() {
        lay();
    }

    private static int turn(int mask) {
        return (mask << 1 | mask >> 3) & 15;
    }

    private void lay() {
        java.util.Arrays.fill(wet, false);
        for (int i = 0; i < pipe.length; i++) {
            pipe[i] = random.nextInt(9) == 0 ? 15 : random.nextInt(3) == 0 ? 5 : 3;
        }
        int r = random.nextInt(ROWS), side = 3;
        in = r;
        for (int c = 0; c < COLS; c++) {
            int goal = random.nextInt(ROWS);
            while (r != goal) {
                int way = goal > r ? 2 : 0;
                pipe[r * COLS + c] = 1 << side | 1 << way;
                r += DY[way];
                side = (way + 2) % 4;
            }
            pipe[r * COLS + c] = 1 << side | 2;
            side = 3;
        }
        out = r;
        for (int i = 0; i < pipe.length; i++) {
            for (int k = random.nextInt(4); k > 0; k--) {
                pipe[i] = turn(pipe[i]);
            }
        }
        at = in * COLS;
        from = 3;
        filled = 0;
        delay = Math.max(8, 26 - level * 2);
    }

    @Override
    public void click(float mx, float my, int button) {
        int c = (int) Math.floor((mx - LEFT) / S), r = (int) Math.floor((my - TOP) / S);
        if (c < 0 || r < 0 || c >= COLS || r >= ROWS) {
            if (button == 0 && mx > W - 24 && delay > 0) {
                score += (int) delay * 5 * level;
                delay = 0;
            }
            return;
        }
        int i = r * COLS + c;
        if (!wet[i] && !(i == at && filled > 0)) {
            int times = button == 1 ? 3 : 1;
            for (int k = 0; k < times; k++) {
                pipe[i] = turn(pipe[i]);
            }
        }
    }

    private int exit() {
        if (pipe[at] == 15) {
            return (from + 2) % 4;
        }
        for (int d = 0; d < 4; d++) {
            if (d != from && (pipe[at] & 1 << d) != 0) {
                return d;
            }
        }
        return -1;
    }

    @Override
    public void step(float dt) {
        if (delay > 0) {
            delay -= dt;
            return;
        }
        if (filled == 0 && (pipe[at] & 1 << from) == 0) {
            end("Oil leaked at a loose joint");
            return;
        }
        filled += dt * (0.7f + level * 0.14f);
        if (filled < 1) {
            return;
        }
        wet[at] = true;
        score += 10 * level;
        int way = exit(), c = at % COLS + DX[way], r = at / COLS + DY[way];
        filled = 0;
        if (c == COLS && r == out) {
            score += 150 * level;
            level++;
            lay();
        } else if (c < 0 || r < 0 || c >= COLS || r >= ROWS) {
            end("Oil ran off the site");
        } else {
            at = r * COLS + c;
            from = (way + 2) % 4;
        }
    }

    @Override
    public String status() {
        return "Refinery " + level + (delay > 0 ? "   Oil in " + (int) Math.ceil(delay) + " s" : "   Oil is flowing");
    }

    private static void arms(GuiGraphics g, float x, float y, int mask, float wide, int colour) {
        Draw.rect(g, x + (S - wide) / 2, y + (S - wide) / 2, wide, wide, colour);
        for (int d = 0; d < 4; d++) {
            if ((mask & 1 << d) != 0) {
                float cx = x + S / 2 + DX[d] * S / 4, cy = y + S / 2 + DY[d] * S / 4;
                float w = DX[d] == 0 ? wide : S / 2, h = DY[d] == 0 ? wide : S / 2;
                Draw.rect(g, cx - w / 2, cy - h / 2, w, h, colour);
            }
        }
    }

    @Override
    public void draw(GuiGraphics g, float x, float y, float mx, float my) {
        Draw.rect(g, x, y, W, H, 0xFF1D1F27);
        for (int i = 0; i < pipe.length; i++) {
            float px = x + LEFT + i % COLS * S, py = y + TOP + i / COLS * S;
            boolean hover = Theme.over(mx + x, my + y, px, py, S, S);
            Draw.rect(g, px + 0.6f, py + 0.6f, S - 1.2f, S - 1.2f, hover && !over ? 0xFF3A3D49 : 0xFF282B35);
            boolean live = wet[i] || i == at && filled > 0;
            arms(g, px, py, pipe[i], 10, 0xFF4A4D59);
            arms(g, px, py, pipe[i], 6.4f, live ? Draw.mix(0xFF8E919D, 0xFFE08A1E, wet[i] ? 1 : filled) : 0xFF8E919D);
        }
        float iy = y + TOP + in * S + S / 2, oy = y + TOP + out * S + S / 2;
        Draw.rect(g, x, iy - 5, LEFT, 10, 0xFFE08A1E);
        Draw.rect(g, x + W - LEFT, oy - 5, LEFT, 10, Theme.GREEN);
        Draw.diamond(g, x + LEFT / 2, iy, 4, 0xFF16171B);
        Draw.diamond(g, x + W - LEFT / 2, oy, 4, 0xFF16171B);
    }
}
