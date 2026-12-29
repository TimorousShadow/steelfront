package dev.timorousshadow.steelfront.client.arcade;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

public final class Sapper extends Game {
    private static final int COLS = 14, ROWS = 9;
    private static final float R = 12, WIDE = 20.8f, HIGH = 18;
    private static final int[] INK = {0, 0xFF6FA8DC, 0xFF25E874, 0xFFFFC43D, 0xFFFF8A3D, 0xFFF03A28, 0xFF8B6CF0};
    private final boolean[] mine = new boolean[COLS * ROWS], open = new boolean[COLS * ROWS], flag = new boolean[COLS * ROWS];
    private boolean laid;
    private int probes = 3;
    private float time;

    private int mines() {
        return Math.min(34, 13 + level * 4);
    }

    private static List<Integer> near(int i) {
        int c = i % COLS, r = i / COLS, s = r % 2 == 0 ? -1 : 0;
        int[][] steps = {{-1, 0}, {1, 0}, {s, -1}, {s + 1, -1}, {s, 1}, {s + 1, 1}};
        List<Integer> out = new ArrayList<>();
        for (int[] d : steps) {
            int a = c + d[0], b = r + d[1];
            if (a >= 0 && b >= 0 && a < COLS && b < ROWS) {
                out.add(b * COLS + a);
            }
        }
        return out;
    }

    private static float px(int i) {
        return 13 + i % COLS * WIDE + (i / COLS % 2 == 0 ? 0 : WIDE / 2);
    }

    private static float py(int i) {
        return 24 + i / COLS * HIGH;
    }

    private int count(int i) {
        return (int) near(i).stream().filter(n -> mine[n]).count();
    }

    private void lay(int safe) {
        List<Integer> clear = near(safe);
        for (int left = mines(); left > 0; ) {
            int at = random.nextInt(mine.length);
            if (!mine[at] && at != safe && !clear.contains(at)) {
                mine[at] = true;
                left--;
            }
        }
        laid = true;
    }

    private void reveal(int from) {
        ArrayDeque<Integer> todo = new ArrayDeque<>(List.of(from));
        while (!todo.isEmpty()) {
            int i = todo.poll();
            if (open[i] || flag[i] || mine[i]) {
                continue;
            }
            open[i] = true;
            score += 5 * level;
            if (count(i) == 0) {
                todo.addAll(near(i));
            }
        }
        for (int i = 0; i < mine.length; i++) {
            if (!mine[i] && !open[i]) {
                return;
            }
        }
        score += Math.max(50, 400 - (int) time * 2) * level;
        level++;
        probes = Math.min(5, probes + 1);
        time = 0;
        laid = false;
        java.util.Arrays.fill(mine, false);
        java.util.Arrays.fill(open, false);
        java.util.Arrays.fill(flag, false);
    }

    private int at(float mx, float my) {
        for (int i = 0; i < mine.length; i++) {
            float dx = mx - px(i), dy = my - py(i);
            if (dx * dx + dy * dy < 95) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void click(float mx, float my, int button) {
        int i = at(mx, my);
        if (i < 0 || open[i]) {
            return;
        }
        if (button == 1) {
            flag[i] = !flag[i];
        } else if (button == 2) {
            probe(i);
        } else if (!flag[i]) {
            if (!laid) {
                lay(i);
            }
            if (mine[i]) {
                open[i] = true;
                end("You stepped on a mine");
            } else {
                reveal(i);
            }
        }
    }

    private void probe(int i) {
        if (laid && probes > 0 && !flag[i]) {
            probes--;
            if (mine[i]) {
                flag[i] = true;
                score += 20 * level;
            } else {
                reveal(i);
            }
        }
    }

    @Override
    public void step(float dt) {
        time += dt;
    }

    @Override
    public String status() {
        int flags = 0;
        for (boolean f : flag) {
            flags += f ? 1 : 0;
        }
        return "Field " + level + "   Mines " + (mines() - flags) + "   Probes " + probes;
    }

    private static void hex(GuiGraphics g, float x, float y, float r, int colour) {
        float w = r * 0.866f;
        Draw.convex(g, colour, x, y - r, x - w, y - r / 2, x - w, y + r / 2, x, y + r, x + w, y + r / 2, x + w, y - r / 2);
    }

    @Override
    public void draw(GuiGraphics g, float x, float y, float mx, float my) {
        int hover = over ? -1 : at(mx, my);
        for (int i = 0; i < mine.length; i++) {
            float cx = x + px(i), cy = y + py(i);
            boolean bang = over && mine[i];
            hex(g, cx, cy, R - 0.6f, bang ? Theme.RED_DARK : open[i] ? 0xFF1B1C22 : i == hover ? 0xFF5D6B4E : (i * 7 + i / COLS) % 3 == 0 ? 0xFF465239 : 0xFF3D4833);
            if (bang) {
                Draw.disc(g, cx, cy, 4, 0xFF111216);
                Draw.disc(g, cx - 1, cy - 1, 1.2f, Theme.WHITE);
            } else if (flag[i]) {
                Draw.rect(g, cx - 2.6f, cy - 5, 1.2f, 10, Theme.WHITE);
                Draw.convex(g, Theme.RED, cx - 1.4f, cy - 5, cx - 1.4f, cy + 0.6f, cx + 5, cy - 2.2f);
            } else if (open[i] && count(i) > 0) {
                Draw.centre(g, Draw.Face.PIXEL, "" + count(i), cx, cy - Draw.half(Draw.Face.PIXEL, 9), 9, INK[count(i)]);
            }
        }
    }
}
