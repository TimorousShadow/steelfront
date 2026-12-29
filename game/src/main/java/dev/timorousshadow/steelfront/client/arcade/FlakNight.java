package dev.timorousshadow.steelfront.client.arcade;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

public final class FlakNight extends Game {
    private static final float GROUND = 182, BEAM = 27;
    private final List<float[]> planes = new ArrayList<>(), shells = new ArrayList<>(), bombs = new ArrayList<>();
    private final int[] city = {3, 3, 3, 3, 3};
    private float aimX = W / 2, aimY = 70, next = 1, heat, night;
    private int downed;

    @Override
    public void click(float mx, float my, int button) {
        if (heat < 0.85f && my < GROUND) {
            heat += 0.17f;
            shells.add(new float[]{mx, my, 0});
        }
    }

    @Override
    public void step(float dt) {
        night += dt;
        level = 1 + (int) (night / 25);
        heat = Math.max(0, heat - dt * 0.32f);
        next -= dt;
        if (next < 0) {
            next = Math.max(0.55f, 2.4f - level * 0.22f) * (0.7f + random.nextFloat() * 0.6f);
            int way = random.nextBoolean() ? 1 : -1;
            planes.add(new float[]{way > 0 ? -14 : W + 14, 22 + random.nextFloat() * 92, way * (24 + level * 4 + random.nextFloat() * 16), random.nextInt(city.length), 0});
        }
        for (float[] p : planes) {
            p[0] += p[2] * dt;
            float goal = 36 + p[3] * 60;
            if (p[4] == 0 && (p[2] > 0 ? p[0] > goal : p[0] < goal)) {
                p[4] = 1;
                bombs.add(new float[]{p[0], p[1] + 5, 0, p[3]});
            }
        }
        planes.removeIf(p -> p[0] < -20 || p[0] > W + 20);
        for (float[] b : bombs) {
            b[2] += dt * 60;
            b[1] += b[2] * dt;
            if (b[1] >= GROUND - 6) {
                city[(int) b[3]] = Math.max(0, city[(int) b[3]] - 1);
            }
        }
        bombs.removeIf(b -> b[1] >= GROUND - 6);
        for (float[] s : shells) {
            s[2] += dt;
            float r = radius(s[2]);
            if (r > 0) {
                planes.removeIf(p -> {
                    boolean hit = Math.hypot(p[0] - s[0], p[1] - s[1]) < r + 5;
                    if (hit) {
                        downed++;
                        score += (p[4] == 0 ? 50 : 20) * level;
                    }
                    return hit;
                });
                bombs.removeIf(b -> {
                    boolean hit = Math.hypot(b[0] - s[0], b[1] - s[1]) < r + 2;
                    score += hit ? 15 * level : 0;
                    return hit;
                });
            }
        }
        shells.removeIf(s -> s[2] > 1.15f);
        int standing = 0;
        for (int c : city) {
            standing += c;
        }
        if (standing == 0) {
            end("The city was lost");
        }
    }

    private static float radius(float age) {
        return age < 0.45f ? 0 : (float) Math.sin(Math.min(1, (age - 0.45f) / 0.7f) * Math.PI) * 17;
    }

    @Override
    public String status() {
        return "Wave " + level + "   Shot down " + downed + (heat > 0.85f ? "   Guns too hot" : "");
    }

    @Override
    public void draw(GuiGraphics g, float x, float y, float mx, float my) {
        if (!over) {
            aimX = Math.max(0, Math.min(W, mx));
            aimY = Math.max(0, Math.min(GROUND - 10, my));
        }
        Draw.vertical(g, x, y, W, H, 0xFF070A14, 0xFF1A2036);
        for (int i = 0; i < 40; i++) {
            Draw.rect(g, x + i * 97 % (int) W, y + i * 53 % 130, 1, 1, 0x60FFFFFF);
        }
        Draw.convex(g, 0x26FFF3C0, x + W / 2 - 3, y + GROUND, x + W / 2 + 3, y + GROUND, x + aimX + BEAM * 0.8f, y + aimY, x + aimX - BEAM * 0.8f, y + aimY);
        Draw.disc(g, x + aimX, y + aimY, BEAM, 0x30FFF3C0);
        for (float[] p : planes) {
            boolean lit = Math.hypot(p[0] - aimX, p[1] - aimY) < BEAM + 6;
            int ink = lit ? 0xFFD6D5DE : 0xFF111629;
            float px = x + p[0], py = y + p[1], way = Math.signum(p[2]);
            Draw.rect(g, px - 10, py - 1.6f, 20, 3.2f, ink);
            Draw.rect(g, px - 2, py - 6, 5, 12, ink);
            Draw.rect(g, px - way * 9 - 1.5f, py - 4, 3, 5, ink);
        }
        for (float[] b : bombs) {
            Draw.rect(g, x + b[0] - 1.2f, y + b[1] - 3, 2.4f, 6, 0xFFFFC43D);
        }
        for (float[] s : shells) {
            float r = radius(s[2]);
            if (r > 0) {
                Draw.disc(g, x + s[0], y + s[1], r, 0x90FF8A3D);
                Draw.disc(g, x + s[0], y + s[1], r * 0.55f, 0xE0FFE9A8);
            } else {
                float t = s[2] / 0.45f;
                Draw.disc(g, x + W / 2 + (s[0] - W / 2) * t, y + GROUND + (s[1] - GROUND) * t, 1.4f, 0xFFFFE9A8);
            }
        }
        Draw.rect(g, x, y + GROUND, W, H - GROUND, 0xFF11131B);
        for (int i = 0; i < city.length; i++) {
            for (int k = 0; k < 4; k++) {
                float tall = (8 + (i * 13 + k * 7) % 14) * (0.25f + city[i] * 0.25f);
                float bx = x + 18 + i * 60 + k * 9;
                Draw.rect(g, bx, y + GROUND - tall, 8, tall, city[i] == 0 ? 0xFF2A2024 : 0xFF2B3352);
                if (city[i] > k % 3) {
                    Draw.rect(g, bx + 3, y + GROUND - tall + 3, 2, 2, 0xFFFFC43D);
                }
            }
        }
        Draw.rect(g, x + 8, y + H - 13, W - 16, 5, 0xFF05060A);
        Draw.rect(g, x + 8, y + H - 13, (W - 16) * Math.min(1, heat), 5, heat > 0.85f ? Theme.RED : Theme.YELLOW);
    }
}
