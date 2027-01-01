package dev.timorousshadow.steelfront.client.god;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.god.GodView;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

final class HudSignal {
    static final float WIDE = 232, HIGH = 52;
    private static final int MARK = 0xFFE0A21E, TEXT = 0xFFD6D5DE;
    private static final String TITLE = "Unidentified signal detected";
    private static final int ACROSS = 10, DOWN = 4;

    private HudSignal() {
    }

    static void digits(GuiGraphics g, String text, float x, float y, float size, int colour, float glitch, long now) {
        float u = size / 12;
        float at = x - 39 * u / 2;
        long step = now / 70;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            float cell = c == ':' ? 3 : 8;
            boolean wrong = c != ':' && GodHud.roll(step * 31 + i) < glitch * 0.45f;
            String s = String.valueOf(wrong ? (char) ('0' + (int) (GodHud.roll(step * 7 + i) * 10)) : c);
            float cx = at + cell * u / 2 + (GodHud.roll(step * 13 + i) - 0.5f) * 3 * glitch;
            float cy = y + (GodHud.roll(step * 17 + i) - 0.5f) * 2.4f * glitch;
            Draw.centre(g, Face.TITLE, s, cx, cy + size / 12, size, Draw.mix(colour, colour & 0xFF000000, 0.34f));
            Draw.centre(g, Face.TITLE, s, cx, cy, size, colour);
            at += (cell + 1) * u;
        }
    }

    private static float wave(float x, double s, float glitch) {
        double speed = 0.55 + 0.35 * Math.sin(s * 0.21);
        double v = Math.sin(x * speed + s * 5) * 0.55 + Math.sin(x * speed * 2.7 - s * 3.1) * 0.25 + Math.sin(x * 0.13 + s * 1.4) * 0.2;
        double swell = 0.45 + 0.55 * Math.pow(Math.sin(x * 0.045 + s * 0.9), 2);
        return (float) (v * swell + (GodHud.roll((long) (x * 7) + (long) (s * 16) * 991) - 0.5) * (0.25 + glitch * 1.6));
    }

    static void panel(GuiGraphics g, float x, float y, GodView v, float left, GodHud.Aim aim, long now, float harm) {
        boolean wait = left <= 0, late = left < 60;
        int mark = late ? Theme.RED : MARK;
        Theme.plate(g, x, y, WIDE, HIGH, 0.96f);
        Draw.window(g, x, y, WIDE, HIGH);
        Draw.glow(g, x + WIDE / 2, y + 2, WIDE * 0.5f, 24, Draw.fade(mark, 0.26f));
        Draw.unwindow(g);
        Theme.title(g, "Unidentified signal", x + 10, y + 7, 10, mark);
        digits(g, GodHud.clock(left), x + WIDE - 28, y + 7, 11, wait && now % 1000 > 620 ? Theme.MUTED : Theme.WHITE, harm, now);
        float tx = x + 10, tw = WIDE - 20, ty = y + 22;
        Theme.box(g, tx, ty, tw, 14, Theme.WELL);
        double s = now % 3_600_000 / 1000.0;
        float share = 1 - Mth.clamp(left * 20 / Math.max(1, v.total()), 0, 1), old = 0;
        for (int i = 0; i <= 90; i++) {
            float high = Mth.clamp(wave(i * 1.6f, s, harm), -1, 1) * 5.4f;
            if (i > 0) {
                Draw.line(g, tx + 2 + (tw - 4) * (i - 1) / 90, ty + 7 + old, tx + 2 + (tw - 4) * i / 90, ty + 7 + high, 0.9f, i / 90f <= share ? mark : Draw.fade(mark, 0.42f));
            }
            old = high;
        }
        Draw.rect(g, tx + 2 + (tw - 4) * share - 0.5f, ty + 1, 1, 12, Theme.WHITE);
        Draw.text(g, Face.PIXEL, "X " + Mth.floor(v.x()) + "  Z " + Mth.floor(v.z()), tx, y + 41.5f, 6.6f, Theme.WHITE);
        String where = aim.here() ? aim.distance() + " to the " + aim.wind() : "In the overworld";
        float rx = x + WIDE - 10;
        if (aim.here()) {
            GodHud.arrow(g, rx - 4, y + 44, 4.2f, aim.turn(), Theme.WHITE);
            rx -= 12;
        }
        Draw.text(g, Face.TEXT, where, rx - Draw.width(Face.TEXT, where, 7), y + 41.2f, 7, TEXT);
    }

    static void announce(GuiGraphics g, float w, float h, float cy, GodView v, GodHud.Aim aim, long now, float t) {
        float in = Mth.clamp(t / 0.45f, 0, 1), out = 1 - Mth.clamp((t - 5.5f) / 0.45f, 0, 1), ease = (1 - (1 - in) * (1 - in) * (1 - in)) * out * out;
        if (ease <= 0.01f) {
            return;
        }
        float wide = 262, high = 62, x = w / 2 - wide / 2, y = cy - high / 2 - (1 - ease) * 16;
        frame(g, x, y, wide, high, TITLE, MARK, ease, 1 - t / 5.95f);
        String where = "X " + Mth.floor(v.x()) + "  Z " + Mth.floor(v.z()) + (aim.here() ? ",  " + aim.distance() + " to the " + aim.wind() : ",  in the overworld");
        Draw.centre(g, Face.PIXEL, where, w / 2, y + 29, 7.4f, Draw.fade(Theme.WHITE, ease));
        Draw.centre(g, Face.TEXT, "Nobody knows what it is. Somebody has to go and look.", w / 2, y + 41, 7.4f, Draw.fade(0xFFE6E4DC, ease));
    }

    static void frame(GuiGraphics g, float x, float y, float w, float h, String title, int mark, float ease, float share) {
        Theme.plate(g, x, y, w, h, Math.max(0.05f, ease * 0.96f));
        Draw.window(g, x, y, w, h);
        Draw.glow(g, x + w / 2, y + 2, w * 0.5f, 26, Draw.fade(mark, 0.3f * ease));
        Draw.unwindow(g);
        float size = Math.min(13, 13 * (w - 60) / Math.max(1, Draw.width(Face.TITLE, title, 13))), wide = Draw.width(Face.TITLE, title, size);
        Theme.title(g, title, x + w / 2 - wide / 2, y + 10, size, Draw.fade(Draw.mix(mark, 0xFFFFFFFF, 0.25f), ease));
        for (int side = -1; side <= 1; side += 2) {
            Draw.diamond(g, x + w / 2 + side * (wide / 2 + 12), y + 10 + size / 2, 3.2f, Draw.fade(mark, ease));
        }
        float bar = (w - 28) * Mth.clamp(share, 0, 1);
        Draw.rect(g, x + 14, y + h - 5.6f, w - 28, 1.6f, Draw.fade(0xFF2A2B33, ease));
        Draw.rect(g, x + w / 2 - bar / 2, y + h - 5.6f, bar, 1.6f, Draw.fade(mark, ease));
    }

    static void cracks(GuiGraphics g, float x, float y, float grow) {
        float ox = x + WIDE * 0.57f, oy = y + HIGH * 0.42f;
        for (int i = 0; i < 9; i++) {
            double a = Math.PI * 2 * (i + GodHud.roll(i + 50) * 0.7) / 9;
            float px = ox, py = oy;
            for (int j = 0; j < 7; j++) {
                float part = Mth.clamp(grow * 7 - j, 0, 1);
                if (part <= 0) {
                    break;
                }
                a += (GodHud.roll(i * 31 + j) - 0.5) * 1.1;
                float step = 12 + GodHud.roll(i * 17 + j) * 10;
                float nx = Mth.clamp(px + (float) Math.cos(a) * step * 1.7f * part, x + 1, x + WIDE - 1), ny = Mth.clamp(py + (float) Math.sin(a) * step * 0.55f * part, y + 1, y + HIGH - 1);
                Draw.line(g, px, py + 0.7f, nx, ny + 0.7f, 1.3f - j * 0.1f, 0xFF050708);
                Draw.line(g, px, py, nx, ny, 0.9f - j * 0.07f, j < 3 ? 0xFFFFE3A0 : Theme.WHITE);
                px = nx;
                py = ny;
            }
        }
        Draw.glow(g, ox, oy, 40 * grow, 20 * grow, Draw.fade(0xFFFFD070, 0.5f * grow));
    }

    private static float[] node(int i, int j) {
        boolean side = i == 0 || i == ACROSS, cap = j == 0 || j == DOWN;
        float a = i + (side ? 0 : (GodHud.roll(i * 71 + j * 13) - 0.5f) * 0.8f);
        float b = j + (cap ? 0 : (GodHud.roll(i * 37 + j * 97 + 5) - 0.5f) * 0.8f);
        return new float[]{a * WIDE / ACROSS, b * HIGH / DOWN};
    }

    static void shards(GuiGraphics g, float x, float y, float t) {
        for (int i = 0; i < ACROSS; i++) {
            for (int j = 0; j < DOWN; j++) {
                float[][] p = {node(i, j), node(i + 1, j), node(i + 1, j + 1), node(i, j + 1)};
                float mx = 0, my = 0;
                for (float[] n : p) {
                    mx += n[0] / 4;
                    my += n[1] / 4;
                }
                long seed = i * 53L + j * 211L;
                float wait = Math.abs(mx - WIDE * 0.57f) / WIDE * 0.55f + (DOWN - j) * 0.05f + GodHud.roll(seed) * 0.16f;
                float dt = Math.max(0, t - wait), gone = 1 - Mth.clamp((dt - 0.45f) / 0.35f, 0, 1);
                if (gone <= 0) {
                    continue;
                }
                float dx = (GodHud.roll(seed + 1) - 0.5f) * 46 * dt, dy = 190 * dt * dt - 10 * dt;
                double a = (GodHud.roll(seed + 2) - 0.5) * 7 * dt;
                float c = (float) Math.cos(a), s = (float) Math.sin(a), shrink = 1 - 0.3f * Math.min(1, dt);
                float[] flat = new float[8], lit = new float[8];
                for (int n = 0; n < 4; n++) {
                    float px = (p[n][0] - mx) * shrink, py = (p[n][1] - my) * shrink;
                    flat[n * 2] = x + mx + dx + px * c - py * s;
                    flat[n * 2 + 1] = y + my + dy + px * s + py * c;
                    lit[n * 2] = flat[n * 2];
                    lit[n * 2 + 1] = flat[n * 2 + 1] - 0.8f;
                }
                Draw.convex(g, Draw.fade(Theme.FRAME, gone * 0.8f), lit);
                Draw.convex(g, Draw.fade(Draw.mix(0xFF1C1D25, 0xFF0F1014, j / 3f + GodHud.roll(seed + 3) * 0.1f), gone), flat);
                if (GodHud.roll(seed + 4) < 0.45f) {
                    float r = 3.4f * shrink;
                    Draw.line(g, x + mx + dx - r * c, y + my + dy - r * s, x + mx + dx + r * c, y + my + dy + r * s, 0.8f, Draw.fade(MARK, gone * 0.6f));
                }
            }
        }
    }
}
