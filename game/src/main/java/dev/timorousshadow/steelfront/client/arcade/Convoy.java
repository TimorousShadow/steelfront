package dev.timorousshadow.steelfront.client.arcade;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class Convoy extends Game {
    private static final int COLS = 26, ROWS = 17;
    private static final float S = 12, TOP = 2;
    private final ArrayDeque<Integer> line = new ArrayDeque<>();
    private final List<Integer> rocks = new ArrayList<>();
    private int dx = 1, dy, nx = 1, ny, grow, crate, depot, sent;
    private float wait;

    public Convoy() {
        for (int i = 0; i < 3; i++) {
            line.addFirst(8 * COLS + 4 + i);
        }
        depot = free();
        crate = free();
    }

    private int free() {
        while (true) {
            int at = random.nextInt(COLS * ROWS);
            int c = at % COLS, r = at / COLS;
            int head = line.peekFirst();
            if (c > 0 && r > 0 && c < COLS - 1 && r < ROWS - 1 && !line.contains(at) && !rocks.contains(at) && at != crate && at != depot && Math.abs(c - head % COLS) + Math.abs(r - head / COLS) > 4) {
                return at;
            }
        }
    }

    @Override
    public void key(int key) {
        int x = key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_A || key == GLFW.GLFW_KEY_Q ? -1 : key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_D ? 1 : 0;
        int y = key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_W || key == GLFW.GLFW_KEY_Z ? -1 : key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_S ? 1 : 0;
        if ((x != 0 || y != 0) && (x != -dx || y != -dy)) {
            nx = x;
            ny = y;
        }
    }

    @Override
    public void step(float dt) {
        wait += dt;
        float pace = Math.max(0.07f, 0.16f - level * 0.008f);
        if (wait < pace) {
            return;
        }
        wait -= pace;
        dx = nx;
        dy = ny;
        int head = line.peekFirst(), c = head % COLS + dx, r = head / COLS + dy, at = r * COLS + c;
        if (c < 0 || r < 0 || c >= COLS || r >= ROWS) {
            end("The convoy left the road");
            return;
        }
        if (rocks.contains(at) || line.contains(at) && at != line.peekLast()) {
            end(rocks.contains(at) ? "The lead truck hit a wreck" : "The convoy crashed into itself");
            return;
        }
        line.addFirst(at);
        if (at == crate) {
            grow++;
            score += 10;
            crate = free();
        } else if (at == depot) {
            int loads = line.size() - 4;
            if (loads > 0) {
                score += loads * loads * 5;
                sent += loads;
                while (line.size() > 4) {
                    line.removeLast();
                }
                level = 1 + sent / 8;
                rocks.add(free());
            }
            depot = free();
        }
        if (grow > 0) {
            grow--;
        } else {
            line.removeLast();
        }
    }

    @Override
    public String status() {
        int loads = line.size() - 3;
        return "Trucks " + loads + "   Worth " + Math.max(0, loads) * Math.max(0, loads) * 5 + "   Delivered " + sent;
    }

    @Override
    public void draw(GuiGraphics g, float x, float y, float mx, float my) {
        y += TOP;
        Draw.rect(g, x, y, COLS * S, ROWS * S, 0xFF6B6048);
        for (int i = 0; i < COLS * ROWS; i++) {
            if ((i * 31 + i / COLS * 17) % 11 == 0) {
                Draw.rect(g, x + i % COLS * S + 3, y + i / COLS * S + 5, 4, 1.4f, 0xFF5D533E);
            }
        }
        float ex = x + depot % COLS * S, ey = y + depot / COLS * S;
        Draw.rect(g, ex, ey, S, S, 0xFF1E8A4C);
        Draw.frame(g, ex, ey, S, S, 1.2f, Theme.GREEN);
        Draw.diamond(g, ex + S / 2, ey + S / 2, 3, Theme.WHITE);
        float qx = x + crate % COLS * S, qy = y + crate / COLS * S;
        Draw.rect(g, qx + 2, qy + 2, S - 4, S - 4, 0xFFC98F3C);
        Draw.rect(g, qx + 2, qy + S / 2 - 0.7f, S - 4, 1.4f, 0xFF7C5520);
        for (int at : rocks) {
            float rx = x + at % COLS * S, ry = y + at / COLS * S;
            Draw.rect(g, rx + 1, ry + 3, S - 2, S - 5, 0xFF2A2622);
            Draw.rect(g, rx + 3, ry + 1.5f, 5, 4, 0xFF7A3B22);
        }
        int n = 0;
        for (int at : line) {
            float tx = x + at % COLS * S, ty = y + at / COLS * S;
            Draw.rect(g, tx + 0.8f, ty + 0.8f, S - 1.6f, S - 1.6f, n == 0 ? 0xFF3F5B34 : 0xFF556B3F);
            if (n == 0) {
                Draw.rect(g, tx + S / 2 - 2 + dx * 3, ty + S / 2 - 2 + dy * 3, 4, 4, 0xFFBFE3F2);
            } else {
                Draw.rect(g, tx + 3, ty + 3, S - 6, S - 6, n < 3 ? 0xFF47592F : 0xFFC98F3C);
            }
            n++;
        }
    }
}
