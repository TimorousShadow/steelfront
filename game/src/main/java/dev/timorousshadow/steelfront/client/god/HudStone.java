package dev.timorousshadow.steelfront.client.god;

import dev.timorousshadow.steelfront.client.Quality;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.god.GodView;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

final class HudStone {
    static final float BANNER = 8;
    private static final float ROUND = 13;
    private static final int PALE = 0xFFEBD3A0, SAND = 0xFFC99C5C, CUT = 0xFF432811, BRIGHT = 0xFFFFEFC6, GOLD = 0xFFF1BE4A, GILT = 0xFFFFE08A, OCHRE = 0xFF9A6418, TURQUOISE = 0xFF2FB9AC, LAPIS = 0xFF2A4C9E, CARNELIAN = 0xFFC6472B;
    private static final float[][] STROKES = {
        {1, 0, 3, 0, 4, 1.5f, 4, 4.5f, 3, 6, 1, 6, 0, 4.5f, 0, 1.5f, 1, 0},
        {0.7f, 1.3f, 2, 0, 2, 6},
        {0, 1.5f, 1, 0, 3, 0, 4, 1.5f, 0, 6, 4, 6},
        {0, 0, 4, 0, 1.9f, 2.5f, 3.2f, 2.7f, 4, 4.2f, 3, 6, 1, 6, 0, 4.9f},
        {3, 6, 3, 0, 0, 4, 4, 4},
        {4, 0, 0.5f, 0, 0.3f, 2.7f, 3, 2.5f, 4, 4, 3, 6, 1, 6, 0, 5},
        {3.5f, 0, 1.2f, 1.4f, 0, 3.8f, 1, 6, 3, 6, 4, 4.5f, 3, 3, 0.5f, 3.2f},
        {0, 0, 4, 0, 1.4f, 6},
        {1, 0, 3, 0, 3.7f, 1.4f, 0, 4.5f, 1, 6, 3, 6, 4, 4.5f, 0.3f, 1.4f, 1, 0},
        {0.5f, 6, 2.8f, 4.6f, 4, 2.2f, 3, 0, 1, 0, 0, 1.5f, 1, 3, 3.5f, 2.8f}};
    private static float seen = -1, ghost, hold, flash, wide;
    private static int phase;
    private static long stepped;

    private HudStone() {
    }

    static void clear() {
        seen = -1;
        ghost = hold = flash = wide = 0;
        phase = 0;
        stepped = 0;
    }

    private static float part(float t, float from, float to) {
        return Mth.clamp((t - from) / (to - from), 0, 1);
    }

    private static int shade(float at) {
        return Draw.mix(PALE, SAND, Mth.clamp(at, 0, 1));
    }

    private static void body(GuiGraphics g, float x, float y, float w, float h, float r, float level, float t) {
        for (float at = 0, step; at < w - 0.01f; at += step) {
            boolean bend = at < r || at >= w - r - 0.01f;
            step = bend ? 1 : Math.min(level < 1 ? 3 : 24, w - r - at);
            step = Math.min(step, w - at);
            float mid = at + step / 2, off = Math.max(0, r - Math.min(mid, w - mid));
            float cut = bend ? r - (float) Math.sqrt(Math.max(0, r * r - off * off)) : 0;
            float top = cut, low = h - cut;
            if (level < 1) {
                float heap = (float) (Math.sin(mid * 0.055 + t * 1.3) * 5 + Math.sin(mid * 0.15 - t * 2) * 1.6) * (1 - level * level);
                top = Math.max(top, h - h * 1.12f * level - heap);
            }
            if (low > top) {
                Draw.vertical(g, x + at, y + top, step, low - top, shade(top / h), shade(low / h));
            }
        }
    }

    private static void grain(GuiGraphics g, float x, float y, float w, float h, float alpha) {
        for (int i = 0; i < 5; i++) {
            float at = y + h * (0.17f + 0.165f * i), from = x + ROUND + GodHud.roll(i + 9) * w * 0.35f, wide = w * (0.25f + GodHud.roll(i + 29) * 0.28f);
            Draw.sideways(g, from, at, wide / 2, 0.5f, 0x007A4E20, Draw.fade(0x2C7A4E20, alpha));
            Draw.sideways(g, from + wide / 2, at, wide / 2, 0.5f, Draw.fade(0x2C7A4E20, alpha), 0x007A4E20);
        }
        int most = Quality.now() == Quality.LOW ? 14 : 46;
        for (int i = 0; i < most; i++) {
            float size = 0.6f + GodHud.roll(i + 700) * 0.8f;
            Draw.rect(g, x + 7 + GodHud.roll(i + 500) * (w - 15), y + 7 + GodHud.roll(i + 600) * (h - 15), size, size, Draw.fade(i % 3 == 0 ? 0x70FFF4D6 : 0x50704418, alpha));
        }
    }

    private static void rim(GuiGraphics g, float x, float y, float w, float h, float r, float t, int light, int dark, float grow) {
        float a = Mth.clamp(grow * 3, 0, 1), b = Mth.clamp(grow * 3 - 1, 0, 1), c = Mth.clamp(grow * 3 - 2, 0, 1), span = w - 2 * r;
        int mid = Draw.mix(light, dark, 0.12f), deep = Draw.mix(light, dark, 0.9f);
        if (a > 0) {
            Draw.rect(g, x + w / 2 - span / 2 * a, y, span * a, t, light);
        }
        if (b > 0) {
            Draw.arc(g, x + w - r, y + r, r - t, r, 0, 90 * b, mid);
            Draw.arc(g, x + r, y + r, r - t, r, 360 - 90 * b, 360, mid);
            Draw.vertical(g, x, y + r, t, (h - 2 * r) * b, mid, deep);
            Draw.vertical(g, x + w - t, y + r, t, (h - 2 * r) * b, mid, deep);
        }
        if (c > 0) {
            Draw.arc(g, x + w - r, y + h - r, r - t, r, 90, 90 + 90 * c, deep);
            Draw.arc(g, x + r, y + h - r, r - t, r, 270 - 90 * c, 270, deep);
            Draw.rect(g, x + r, y + h - t, span / 2 * c, t, dark);
            Draw.rect(g, x + w - r - span / 2 * c, y + h - t, span / 2 * c, t, dark);
        }
    }

    private static void inlay(GuiGraphics g, float x, float y, float w, float grow) {
        int n = (int) (w / 9) | 1;
        float step = w / n;
        for (int i = 0; i < n; i++) {
            int k = Math.abs(i - n / 2);
            float pop = GodHud.ease(grow * 3 - k * 2f / (n / 2f));
            if (pop <= 0) {
                continue;
            }
            int colour = k % 4 == 0 ? k % 8 == 0 ? CARNELIAN : LAPIS : TURQUOISE;
            float cx = x + step * (i + 0.5f), wide = (step - 1) * pop;
            Draw.rect(g, cx - step / 2, y - 0.5f, step, 3.4f, Draw.fade(OCHRE, pop));
            Draw.rect(g, cx - wide / 2, y, wide, 2.4f, Draw.mix(colour, 0xFFFFFFFF, (1 - Math.min(1, grow * 3 - k * 2f / (n / 2f))) * 0.7f));
            Draw.rect(g, cx - wide / 2, y, wide, 0.6f, 0x60FFFFFF);
        }
    }

    static void cartouche(GuiGraphics g, float x, float y, float w, float h, float level, float rim, float inlay, float t) {
        if (rim > 0) {
            rim(g, x - 1.3f, y - 1.3f, w + 2.6f, h + 2.6f, ROUND + 1.3f, 1.8f, 0xFF3A2410, 0xFF241408, rim);
        }
        if (level > 0) {
            body(g, x + 1, y + 1, w - 2, h - 2, ROUND - 1, level, t);
        }
        if (level >= 1) {
            grain(g, x, y, w, h, 1);
        }
        if (rim > 0) {
            rim(g, x, y, w, h, ROUND, 2.2f, GILT, 0xFFB67A20, rim);
            rim(g, x + 2.2f, y + 2.2f, w - 4.4f, h - 4.4f, ROUND - 2.2f, 0.7f, 0xFF6E4414, 0xFF8A5A1E, rim);
        }
        if (inlay > 0) {
            inlay(g, x + ROUND, y + 3.6f, w - 2 * ROUND, inlay);
            inlay(g, x + ROUND, y + h - 6, w - 2 * ROUND, inlay);
        }
    }

    private static void shine(GuiGraphics g, float x, float y, float w, float h, float t) {
        float at = x + ROUND + (w - 2 * ROUND - 26) * t, k = (float) Math.sin(Math.PI * t) * 0.55f;
        if (k > 0.01f) {
            int c = Draw.fade(0xFFFFF6D8, k);
            Draw.sideways(g, at, y + 1, 13, h - 2, 0x00FFF6D8, c);
            Draw.sideways(g, at + 13, y + 1, 13, h - 2, c, 0x00FFF6D8);
        }
    }

    static void sun(GuiGraphics g, float x, float y, float r, float spin, float alpha, boolean dark) {
        int rim = dark ? 0xFFE03A22 : GOLD, core = dark ? 0xFF160A08 : GILT;
        Draw.glow(g, x, y, r * 2.6f, r * 2.6f, Draw.fade(dark ? 0xFFE03A22 : 0xFFFFC44A, 0.5f * alpha));
        for (int i = 0; i < 16; i++) {
            double a = Math.toRadians(spin + i * 22.5);
            float c = (float) Math.cos(a), s = (float) Math.sin(a), far = r * (i % 2 == 0 ? 1.62f : 1.36f), near = r * 1.08f, half = r * (i % 2 == 0 ? 0.17f : 0.12f);
            Draw.convex(g, Draw.fade(i % 2 == 0 ? rim : dark ? 0xFF7E1E14 : 0xFFD98B22, alpha), x + c * far, y + s * far, x + c * near - s * half, y + s * near + c * half, x + c * near + s * half, y + s * near - c * half);
        }
        Draw.disc(g, x, y, r, Draw.fade(dark ? 0xFF7E1E14 : 0xFF8A5212, alpha));
        Draw.disc(g, x, y, r * 0.9f, Draw.fade(rim, alpha));
        Draw.disc(g, x, y, r * 0.72f, Draw.fade(dark ? core : 0xFFE39A26, alpha));
        Draw.disc(g, x, y - r * 0.05f, r * 0.64f, Draw.fade(core, alpha));
        for (int i = 0; i < 8; i++) {
            double a = Math.toRadians(-spin * 1.6 + i * 45);
            Draw.diamond(g, x + (float) Math.cos(a) * r * 0.81f, y + (float) Math.sin(a) * r * 0.81f, r * 0.075f, Draw.fade(dark ? 0xFF160A08 : 0xFF8A5212, alpha));
        }
        float turn = (float) Math.cos(Math.toRadians(spin * 2));
        float wide = Math.max(0.03f, Math.abs(turn)) * r * 0.34f;
        Draw.convex(g, Draw.fade(dark ? 0xFF7E1E14 : 0xFFFFF7DC, alpha * 0.85f), x, y - r * 0.48f, x + wide, y, x, y + r * 0.42f, x - wide, y);
    }

    private static void wing(GuiGraphics g, float x, float y, int side, float open, float size, float alpha, boolean dark) {
        int[][] coat = dark ? new int[][]{{0xFF3A1512, 0xFF571C15}, {0xFF7E1E14, 0xFF571C15}, {0xFFB0301C, 0xFF7E1E14}} : new int[][]{{LAPIS, 0xFF223E82}, {GOLD, 0xFFD2952C}, {TURQUOISE, 0xFF238F86}};
        for (int tier = 0; tier < 3; tier++) {
            int n = 13 - tier;
            for (int i = n - 1; i >= 0; i--) {
                float u = i / 12f, rise = (float) Math.sin(u * Math.PI * 0.62) * 9 * open;
                float bx = (11 + i * 7.4f * open) * size, by = (-3 - rise) * size;
                float far = (26 - 9 * u * u) * (1 - tier * 0.3f) * size * (0.35f + 0.65f * open);
                double a = Math.toRadians(90 - (18 + 44 * u) * open);
                float c = (float) Math.cos(a), s = (float) Math.sin(a), half = 3.5f * size;
                float ex = bx + c * far, ey = by + s * far;
                float[] p = {bx - s * half, by + c * half, ex - s * half * 0.9f, ey + c * half * 0.9f, ex + c * half * 0.8f, ey + s * half * 0.8f, ex + s * half * 0.9f, ey - c * half * 0.9f, bx + s * half, by - c * half};
                for (int j = 0; j < p.length; j += 2) {
                    p[j] = x + side * p[j];
                    p[j + 1] += y;
                }
                Draw.convex(g, Draw.fade(coat[tier][i % 2], alpha), p);
                if (tier == 0) {
                    Draw.diamond(g, x + side * (ex - c * 1.2f * size), y + ey - s * 1.2f * size, 1.7f * size, Draw.fade(dark ? 0xFFE03A22 : CARNELIAN, alpha));
                }
            }
        }
        float px = 0, py = 0;
        for (int i = 0; i <= 13; i++) {
            float u = i / 12f, nx = x + side * (9 + i * 7.4f * open) * size, ny = y + (-4.4f - (float) Math.sin(u * Math.PI * 0.62) * 9 * open) * size;
            if (i > 0) {
                Draw.line(g, px, py, nx, ny, 2.6f * size, Draw.fade(dark ? 0xFFE03A22 : GILT, alpha));
            }
            px = nx;
            py = ny;
        }
    }

    private static void dot(GuiGraphics g, float x, float y, float r, int colour) {
        float c = r * 0.866f, s = r * 0.5f;
        Draw.convex(g, colour, x, y - r, x + c, y - s, x + c, y + s, x, y + r, x - c, y + s, x - c, y - s);
    }

    private static void carve(GuiGraphics g, float[] s, float x, float y, float u, float t, float grow, int leaf) {
        int n = s.length / 2 - 1;
        int[] ink = {Draw.fade(BRIGHT, 0.85f), CUT, leaf};
        float[] fat = {t, t, t * 0.42f}, off = {t * 0.34f, 0, 0};
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i < n; i++) {
                float part = Mth.clamp(grow * n - i, 0, 1);
                if (part <= 0) {
                    break;
                }
                float ax = x + s[i * 2] * u + off[pass], ay = y + s[i * 2 + 1] * u + off[pass];
                float bx = x + Mth.lerp(part, s[i * 2], s[i * 2 + 2]) * u + off[pass], by = y + Mth.lerp(part, s[i * 2 + 1], s[i * 2 + 3]) * u + off[pass];
                Draw.line(g, ax, ay, bx, by, fat[pass], ink[pass]);
                if (i == 0) {
                    dot(g, ax, ay, fat[pass] / 2, ink[pass]);
                }
                dot(g, bx, by, fat[pass] / 2, ink[pass]);
            }
        }
    }

    static float wide(String text, float high) {
        float w = 0;
        for (char c : text.toCharArray()) {
            w += c == ':' ? high * 0.42f : high * 0.9f;
        }
        return w;
    }

    static void digits(GuiGraphics g, String text, float cx, float y, float high, float grow, int leaf) {
        float t = high * 0.17f, u = (high - t) / 6, at = cx - wide(text, high) / 2;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            float cell = c == ':' ? high * 0.42f : high * 0.9f, mine = Mth.clamp(grow * 2.2f - i * 0.24f, 0, 1);
            if (mine > 0 && c == ':') {
                for (int j = 0; j < 2; j++) {
                    float cy = y + high * (0.32f + 0.36f * j);
                    Draw.diamond(g, at + cell / 2 + t * 0.34f, cy + t * 0.34f, t * 0.8f * mine, Draw.fade(BRIGHT, 0.85f));
                    Draw.diamond(g, at + cell / 2, cy, t * 0.8f * mine, CUT);
                    Draw.diamond(g, at + cell / 2, cy, t * 0.36f * mine, leaf);
                }
            } else if (mine > 0) {
                carve(g, STROKES[c - '0'], at + (cell - 4 * u) / 2, y + t / 2, u, t, mine, leaf);
            }
            at += cell;
        }
    }

    private static void etched(GuiGraphics g, Face face, String text, float x, float y, float size, int colour, float alpha) {
        Draw.centre(g, face, text, x + 0.4f, y + 0.5f, size, Draw.fade(BRIGHT, 0.7f * alpha));
        Draw.centre(g, face, text, x, y, size, Draw.fade(colour, alpha));
    }

    private static void pour(GuiGraphics g, float x, float y, float w, float h, float t, float level) {
        int most = Quality.now() == Quality.LOW ? 70 : 300;
        for (int i = 0; i < 5; i++) {
            float lane = x + 8 + (w - 16) * (i + 0.5f) / 5, on = part(t, 0.4f + i % 3 * 0.1f, 0.6f + i % 3 * 0.1f), off = part(t, 1.3f + i % 2 * 0.15f, 1.55f + i % 2 * 0.15f);
            float from = (h + 4) * off * off, to = Math.min(h - h * level + 3, h * on * on);
            for (int j = -1; j <= 1 && to > from; j++) {
                float sway = (GodHud.roll((long) (t * 30) * 7 + i * 5 + j) - 0.5f) * 0.8f, fat = j == 0 ? 2.2f : 1.1f;
                Draw.vertical(g, lane + j * 1.7f - fat / 2 + sway, y + from, fat, to - from, j == 0 ? 0xFFFFEBC0 : 0xC0E2BC78, j == 0 ? 0xFFE6BE7C : 0x80C99450);
            }
        }
        for (int i = 0; i < most; i++) {
            float from = 0.3f + GodHud.roll(i + 1000) * 1.5f, dt = t - from;
            if (dt < 0 || dt > 1) {
                continue;
            }
            float lane = (i % 5 + 0.5f) / 5 + (GodHud.roll(i + 2000) - 0.5f) * 0.09f;
            float px = x + 8 + (w - 16) * lane, fall = 2 + 20 * dt + 130 * dt * dt, floor = h - h * level + 2;
            boolean spill = i % 2 == 0;
            if (fall > (spill ? h + 46 : floor)) {
                continue;
            }
            float size = 0.9f + GodHud.roll(i + 3000) * 0.9f;
            Draw.rect(g, px, y + fall, size * 0.8f, size * 1.7f, Draw.fade(i % 3 == 0 ? 0xFFFFE9B8 : i % 3 == 1 ? 0xFFE2BC78 : 0xFFB98443, spill ? 1 - part(fall, h, h + 46) : 1));
        }
    }

    private static void trickle(GuiGraphics g, float x, float y, float w, float h, long now, float alpha) {
        int most = Quality.now() == Quality.LOW ? 6 : 20;
        for (int i = 0; i < most; i++) {
            float life = 900 + GodHud.roll(i + 40) * 700, at = (now % 1_000_000 + GodHud.roll(i) * 5000) / life, u = at % 1;
            float lane = GodHud.roll(i * 101L + (long) at);
            float size = 0.8f + GodHud.roll(i + 80) * 0.6f;
            Draw.rect(g, x + ROUND + (w - 2 * ROUND) * lane, y + h + 1 + u * u * 24, size, size * 1.4f, Draw.fade(i % 2 == 0 ? 0xFFF3D595 : 0xFFC99450, alpha * (1 - u)));
        }
    }

    private static void where(GuiGraphics g, float x, float y, GodHud.Aim aim, float alpha) {
        Draw.disc(g, x + 0.5f, y + 0.6f, 9.4f, Draw.fade(BRIGHT, 0.6f * alpha));
        Draw.disc(g, x, y, 9.2f, Draw.fade(0xFF6E4414, alpha));
        Draw.disc(g, x, y, 8.2f, Draw.fade(0xFF1E6F69, alpha));
        Draw.arc(g, x, y, 8, 9, 0, 360, Draw.fade(GOLD, alpha));
        if (aim.here()) {
            GodHud.arrow(g, x, y, 5.8f, aim.turn(), Draw.fade(GILT, alpha));
        } else {
            Draw.diamond(g, x, y, 2.4f, Draw.fade(GILT, alpha));
        }
    }

    static void awake(GuiGraphics g, float w, float y, GodView v, float left, GodHud.Aim aim, long now, float t) {
        float wide = HudSignal.WIDE, high = HudSignal.HIGH, x = w / 2 - wide / 2, cx = w / 2;
        if (t < 0.38f) {
            float grow = part(t, 0, 0.38f), shake = 2.6f * grow;
            float sx = (GodHud.roll(now / 24) - 0.5f) * shake, sy = (GodHud.roll(now / 24 + 9) - 0.5f) * shake;
            HudSignal.panel(g, x + sx, y + sy, v, left, aim, now, 0.4f + 0.6f * grow);
            HudSignal.cracks(g, x + sx, y + sy, grow);
            return;
        }
        float level = part(t, 0.42f, 1.5f), rim = part(t, 1.1f, 1.85f), gems = part(t, 1.5f, 2.3f);
        level = level * level * (3 - 2 * level);
        float shown = GodHud.ease(part(t, 1.5f, 2.1f)), cut = part(t, 1.55f, 2.45f);
        if (level < 1) {
            Draw.round(g, x + 1, y + 1, wide - 2, high - 2, ROUND - 1, Draw.fade(0xF0150F09, 1 - part(t, 0.95f, 1.35f)));
        }
        if (t > 1.3f) {
            Draw.glow(g, cx, y + high / 2, wide * 0.62f, 46, Draw.fade(0xFFFFC44A, 0.24f * (float) Math.sin(Math.PI * part(t, 1.3f, 2.8f)) + 0.06f));
        }
        cartouche(g, x, y, wide, high, level, rim, gems, t);
        if (t < 3.2f) {
            pour(g, x, y, wide, high, t, level);
            HudSignal.shards(g, x, y, t - 0.38f);
            if (t < 0.9f) {
                float drop = t - 0.38f;
                HudSignal.digits(g, GodHud.clock(left), x + wide - 28, y + 7 + drop * drop * 130, 11, Draw.fade(0xFFFFE3A0, 1 - part(t, 0.55f, 0.9f)), 0.5f + drop, now);
            }
            shine(g, x, y, wide, high, part(t, 2, 2.9f));
        }
        if (t > 1.5f) {
            float size = 9 * shown;
            sun(g, x + 32, y + high / 2 + (1 - shown) * 16, Math.max(0.5f, size), t * 24 + (1 - shown) * 300, shown, false);
            where(g, x + wide - 34, y + 22.5f, aim, shown);
            etched(g, Face.PIXEL, aim.distance(), x + wide - 34, y + 36.8f, 6.2f, CUT, shown);
            etched(g, Face.PIXEL, "THE SAND IS WAKING", cx, y + 9.6f, 6.6f, CUT, shown);
            etched(g, Face.PIXEL, "X " + Mth.floor(v.x()) + "  Z " + Mth.floor(v.z()), cx, y + 37.6f, 6.2f, 0xFF6A4318, shown);
            digits(g, GodHud.clock(left), cx, y + 17, 17, cut, left < 10 ? 0xFFFF7A4A : GOLD);
            chips(g, cx - 36, y + 17, 72, t);
        }
        if (t > 2) {
            trickle(g, x, y, wide, high, now, part(t, 2, 3));
        }
    }

    private static void chips(GuiGraphics g, float x, float y, float w, float t) {
        for (int i = 0; i < 40; i++) {
            float from = 1.55f + i / 40f * 0.85f, dt = t - from;
            if (dt > 0 && dt < 0.5f) {
                float px = x + w * i / 40 + (GodHud.roll(i + 60) - 0.5f) * 30 * dt, py = y + GodHud.roll(i + 90) * 16 - 16 * dt + 150 * dt * dt;
                Draw.rect(g, px, py, 1.1f, 1.1f, Draw.fade(i % 2 == 0 ? 0xFF8A5A26 : BRIGHT, 1 - dt * 2));
            }
        }
    }

    private static void step(GodView v, long now) {
        float share = Mth.clamp(v.health() / Math.max(1, v.most()), 0, 1);
        float dt = stepped == 0 ? 0 : Math.min(0.2f, (now - stepped) / 1000f);
        stepped = now;
        if (seen < 0) {
            seen = ghost = share;
            phase = v.phase();
        }
        if (share < seen - 0.0005f) {
            hold = ghost - seen > 0.002f ? Math.max(hold, 0.25f) : 0.55f;
        }
        seen = share;
        hold = Math.max(0, hold - dt);
        if (ghost < seen) {
            ghost = seen;
        } else if (hold <= 0) {
            ghost = Math.max(seen, ghost - dt * (0.05f + (ghost - seen) * 2.6f));
        }
        if (v.phase() != phase) {
            phase = v.phase();
            flash = 1;
        }
        flash = Math.max(0, flash - dt * 1.1f);
    }

    private static void groove(GuiGraphics g, float x, float y, float w, float h) {
        Draw.rect(g, x - 1, y - 0.6f, w + 2.4f, h + 2, Draw.fade(BRIGHT, 0.75f));
        Draw.rect(g, x - 1.4f, y - 1.4f, w + 2.4f, h + 2.2f, 0xFF6E4414);
        Draw.vertical(g, x, y, w, h, 0xFF1B0F07, 0xFF38220F);
    }

    static void fight(GuiGraphics g, float w, float y, GodView v, float left, GodHud.Aim aim, long now, float t, boolean inside) {
        step(v, now);
        float wide = Mth.lerp(GodHud.ease(t / 0.6f), HudSignal.WIDE, 284), high = 54, x = w / 2 - wide / 2, in = GodHud.ease((t - 0.3f) / 0.5f);
        float taken = Mth.clamp(v.taken(), 0, 1), fear = part(taken, 0.6f, 0.95f), beat = 0.5f + 0.5f * Mth.sin(now % 100_000 / 1000f * (4 + 5 * fear));
        if (fear > 0) {
            Draw.glow(g, w / 2, y + high / 2, wide * 0.66f, 50, Draw.fade(0xFFE0301A, fear * (0.22f + 0.22f * beat)));
        }
        if (flash > 0) {
            Draw.glow(g, w / 2, y + high / 2, wide * 0.7f, 60, Draw.fade(0xFFFFE6A0, flash * 0.6f));
        }
        cartouche(g, x, y, wide, high, 1, 1, 1, t);
        trickle(g, x, y, wide, high, now, 1);
        float spin = now % 720_000 / 1000f * (v.phase() >= 3 ? 70 : v.phase() == 2 ? 45 : 24);
        sun(g, x + 25, y + high / 2, 8.8f, spin, 1, fear > 0.5f);
        float a = x + 46, b = x + wide - 15, room = b - a;
        if (in <= 0) {
            return;
        }
        float name = Draw.width(Face.TITLE, "OSIRIS", 9.6f);
        Draw.text(g, Face.TITLE, "OSIRIS", a + 0.6f, y + 9.6f, 9.6f, Draw.fade(BRIGHT, in));
        Draw.text(g, Face.TITLE, "OSIRIS", a, y + 9, 9.6f, Draw.fade(CUT, in));
        Draw.text(g, Face.TEXT, "Lord of the Silent Land", a + name + 6, y + 18.6f - 4.55f, 6.5f, Draw.fade(0xFF5E3A14, in));
        String clock = GodHud.clock(left);
        digits(g, clock, b - wide(clock, 9.6f) / 2, y + 9, 9.6f, in, left < 60 ? 0xFFFF7A4A : GOLD);
        health(g, v, a, y + 22.4f, room, 9, now, in);
        float ty = y + 35.4f, shake = fear > 0 ? (GodHud.roll(now / 40) - 0.5f) * fear * 1.2f : 0;
        int ink = Draw.mix(CUT, 0xFFA01E10, fear * (0.5f + 0.5f * beat));
        String label = fear > 0.7f ? "Technology almost lost" : "Technology reclaimed", share = Math.round(taken * 100) + "%";
        Draw.text(g, Face.PIXEL, label, a + shake, ty, 6.2f, Draw.fade(ink, in));
        Draw.right(g, Face.PIXEL, share, b + shake, ty, 6.2f, Draw.fade(ink, in));
        if (!inside) {
            float l = a + Draw.width(Face.PIXEL, label, 6.2f) + 6, r = b - Draw.width(Face.PIXEL, share, 6.2f) - 6, dw = Draw.width(Face.PIXEL, aim.distance(), 6.2f) + (aim.here() ? 9 : 0), dx = (l + r - dw) / 2;
            if (aim.here()) {
                GodHud.arrow(g, dx + 3, ty + 1.9f, 3.4f, aim.turn(), Draw.fade(0xFF1E6F69, in));
            }
            Draw.right(g, Face.PIXEL, aim.distance(), dx + dw, ty, 6.2f, Draw.fade(0xFF1E6F69, in));
        }
        float my = y + 42.4f;
        Draw.rect(g, a - 0.6f, my - 0.6f, room + 1.2f, 4.2f, 0xFF6E4414);
        Draw.rect(g, a, my, room, 3, 0xFF21130A);
        int top = taken < 0.5f ? Draw.mix(TURQUOISE, GOLD, taken * 2) : Draw.mix(GOLD, 0xFFF03A1E, taken * 2 - 1);
        Draw.vertical(g, a, my, room * taken * in, 3, Draw.mix(top, 0xFFFFFFFF, 0.2f + fear * beat * 0.3f), Draw.mix(top, 0xFF000000, 0.2f));
        for (int i = 1; i < 10; i++) {
            Draw.rect(g, a + room * i / 10 - 0.3f, my, 0.6f, 3, 0x80301A0A);
        }
        if (taken > 0.01f && taken < 1) {
            Draw.glow(g, a + room * taken * in, my + 1.5f, 6, 5, Draw.fade(top, 0.5f + 0.4f * beat));
        }
    }

    private static void health(GuiGraphics g, GodView v, float x, float y, float w, float h, long now, float in) {
        boolean shield = v.pillars() > 0;
        int top = v.phase() >= 3 ? 0xFFF0604A : v.phase() == 2 ? 0xFFF7A046 : 0xFFF8CF5E, low = v.phase() >= 3 ? 0xFF8E1F18 : v.phase() == 2 ? 0xFFAC4A16 : 0xFFB7741A;
        groove(g, x, y, w, h);
        float full = w * seen * in, trail = w * ghost * in;
        if (trail > full) {
            Draw.vertical(g, x + full, y, trail - full, h, 0xFFFFF3D2, 0xFFE8C48A);
        }
        Draw.vertical(g, x, y, full, h, top, low);
        Draw.rect(g, x, y, full, 1, 0x70FFFFFF);
        if (trail > full + 0.5f) {
            Draw.glow(g, x + full, y + h / 2, 7, 9, 0xB0FFF6DC);
        }
        if (shield) {
            Draw.vertical(g, x, y, w, h, 0xF05CE0D2, 0xF0146C66);
            for (float at = now % 1400 / 1400f * 22 - 22; at < w; at += 22) {
                float l = Math.max(0, at), r = Math.min(w, at + 11);
                if (r > l) {
                    Draw.sideways(g, x + l, y, r - l, h, 0x00FFFFFF, 0x38FFFFFF);
                }
            }
            Draw.frame(g, x, y, w, h, 0.8f, 0xFFB6FFF4);
        }
        for (int i = 1; i <= 2 && !shield; i++) {
            float at = x + w * (i == 1 ? 0.33f : 0.66f);
            Draw.rect(g, at - 0.5f, y, 1, h, 0xFF2A180B);
            for (int side = -1; side <= 1; side += 2) {
                Draw.diamond(g, at, y + h / 2 + side * (h / 2 + 0.4f), 2.3f, 0xFF3A2410);
                Draw.diamond(g, at, y + h / 2 + side * (h / 2 + 0.4f), 1.5f, GILT);
            }
        }
        if (flash > 0) {
            Draw.rect(g, x, y, w, h, Draw.fade(0xFFFFFFFF, flash * 0.8f));
        }
        float ty = y + h / 2 - Draw.half(Face.PIXEL, 6.4f);
        if (!shield) {
            String text = seen > 0 && seen < 0.01f ? "1%" : Math.round(seen * 100) + "%";
            Draw.centre(g, Face.PIXEL, text, x + w / 2 + 0.5f, ty + 0.6f, 6.4f, 0xD0200F05);
            Draw.centre(g, Face.PIXEL, text, x + w / 2, ty, 6.4f, 0xFFFFFFFF);
            return;
        }
        String text = v.pillars() == 1 ? "Shielded, 1 pillar left" : "Shielded, " + v.pillars() + " pillars left";
        float tw = Draw.width(Face.PIXEL, text, 6.4f), all = tw + 6 + 4 * 6.4f, at = x + w / 2 - all / 2;
        Draw.text(g, Face.PIXEL, text, at + 0.5f, ty + 0.6f, 6.4f, 0xD0062A28);
        Draw.text(g, Face.PIXEL, text, at, ty, 6.4f, 0xFFFFFFFF);
        for (int i = 0; i < 4; i++) {
            float px = at + tw + 9 + i * 6.4f;
            boolean up = i < v.pillars();
            Draw.convex(g, up ? 0xFFFFE79A : 0x70062A28, px, y + 1.3f, px + 1.3f, y + 2.8f, px + 1.9f, y + h - 1.2f, px - 1.9f, y + h - 1.2f, px - 1.3f, y + 2.8f);
        }
    }

    static void silence(GuiGraphics g, float w, float h, float y, float left, long now) {
        if (left <= 0) {
            return;
        }
        float cx = w / 2, in = Mth.clamp(left * 4, 0, 1), beat = 0.5f + 0.5f * Mth.sin(now % 100_000 / 1000f * 7);
        int edge = Draw.fade(0xFF1FA89A, in * (0.16f + 0.12f * beat));
        Draw.lift(g, -30, () -> {
            Draw.sideways(g, 0, 0, 90, h, edge, edge & 0xFFFFFF);
            Draw.sideways(g, w - 90, 0, 90, h, edge & 0xFFFFFF, edge);
        });
        HudSignal.frame(g, cx - 116, y, 232, 44, "Technology silenced", Theme.TEAL, in, left / 6);
        int s = Mth.ceil(left);
        Draw.centre(g, Face.PIXEL, "Guns and engines are dead for " + s + (s == 1 ? " second" : " seconds"), cx, y + 28, 7, Draw.fade(Theme.WHITE, in));
    }

    static void banner(GuiGraphics g, float w, float cy, boolean won, float t) {
        float out = 1 - part(t, BANNER - 0.9f, BANNER), in = GodHud.ease(t / 0.4f) * out, cx = w / 2, half = Math.min(310, w / 2);
        int back = won ? 0x2A1A08 : 0x150504;
        int edge = Draw.fade(won ? GOLD : 0xFFE03A22, in);
        float reach = half * GodHud.ease(t / 0.7f);
        GodHud.band(g, cx, cy - 46, half, 96, Math.round(0xD8 * in) << 24 | back);
        GodHud.band(g, cx, cy - 46, reach, 1, edge);
        GodHud.band(g, cx, cy + 49, reach, 1, edge);
        float open = GodHud.ease((t - 0.25f) / 1.1f), pulse = 1 + 0.03f * Mth.sin(t * 2.4f);
        Draw.glow(g, cx, cy - 18, 130 * open, 44, Draw.fade(won ? 0xFFFFC44A : 0xFFE0301A, 0.3f * in));
        for (int side = -1; side <= 1; side += 2) {
            wing(g, cx, cy - 18, side, open, 1, in, !won);
        }
        sun(g, cx, cy - 18, 10.5f * pulse * GodHud.ease(t / 0.5f) + 0.1f, t * (won ? 30 : -18), in, !won);
        String title = won ? "OSIRIS HAS FALLEN" : "OSIRIS HAS WON";
        float size = 18, x = cx - Draw.width(Face.TITLE, title, size) / 2;
        for (int i = 0; i < title.length(); i++) {
            String c = title.substring(i, i + 1);
            float drop = GodHud.ease((t - 0.7f - i * 0.05f) / 0.35f);
            if (drop <= 0 || c.equals(" ")) {
                continue;
            }
            float px = x + Draw.width(Face.TITLE, title.substring(0, i + 1), size) - Draw.width(Face.TITLE, c, size), py = cy + 8 - (1 - drop) * 12;
            Draw.text(g, Face.TITLE, c, px + 0.8f, py + 1.4f, size, Draw.fade(won ? 0xFF5A3208 : 0xFF3A0804, drop * out));
            Draw.text(g, Face.TITLE, c, px, py, size, Draw.fade(Draw.mix(won ? GILT : 0xFFFF6A50, 0xFFFFFFFF, (1 - part(t, 0.9f + i * 0.05f, 1.6f + i * 0.05f)) * 0.8f), drop * out));
        }
        float late = GodHud.ease((t - 1.7f) / 0.5f) * out;
        Draw.centre(g, Face.TEXT, won ? "Technology stays yours. The land will go back to what it was." : "He took part of your technology. Machines run slower for 10 minutes.", cx, cy + 34, 8, Draw.fade(won ? 0xFFF8E8C4 : 0xFFF2CFC6, late));
        int most = Quality.now() == Quality.LOW ? 20 : 70;
        for (int i = 0; i < most; i++) {
            float u = (t * (0.16f + GodHud.roll(i + 7) * 0.2f) + GodHud.roll(i)) % 1, px = cx - 210 + 420 * ((GodHud.roll(i + 300) + t * 0.03f) % 1);
            float far = 1 - Math.abs(px - cx) / 210, size2 = 0.8f + GodHud.roll(i + 90) * 0.9f;
            Draw.rect(g, px, won ? cy + 46 - u * 90 : cy - 44 + u * 90, size2, size2, Draw.fade(won ? 0xFFFFE2A0 : 0xFF9A4A34, in * far * (float) Math.sin(Math.PI * u) * 0.9f));
        }
    }

    static void after(GuiGraphics g, float w, float y, float left) {
        String text = "The land returns in " + (Mth.ceil(left) / 60) + ":" + String.format(java.util.Locale.ROOT, "%02d", Mth.ceil(left) % 60);
        float wide = Draw.width(Face.PIXEL, text, 7) + 26, x = w / 2 - wide / 2, high = 18;
        Draw.round(g, x - 1, y - 1, wide + 2, high + 2, 9.9f, 0xFF3A2410);
        Draw.round(g, x, y, wide, high, 8.9f, GOLD);
        Draw.round(g, x + 1.6f, y + 1.6f, wide - 3.2f, high - 3.2f, 7.3f, 0xFFDDBA7C);
        etched(g, Face.PIXEL, text, w / 2, y + high / 2 - Draw.half(Face.PIXEL, 7), 7, CUT, 1);
    }
}
