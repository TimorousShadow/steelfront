package dev.timorousshadow.steelfront.client.ui;

import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;

public final class Theme {
    public static final int BACK = 0xFF1E1D23, FRAME = 0xFF43424F, DEEP = 0xFF16171B, BOX = 0xFF282732, EDGE = 0xFF33343C, LIP = 0xFF2D2C37, WELL = 0xFF0D0E11;
    public static final int WHITE = 0xFFF6F4EC, MUTED = 0xFF93929F, DIM = 0xFF5F5E6B;
    public static final int RED = 0xFFF03A28, RED_DARK = 0xFFAF2218, BLUE = 0xFF6FA8DC, BLUE_DARK = 0xFF2F5FA8, GREEN = 0xFF25E874, YELLOW = 0xFFFFC43D, VIOLET = 0xFF8B6CF0, TEAL = 0xFF22A89A, PINK = 0xFFA23A5E;

    private Theme() {
    }

    public static int lamp(float value) {
        return value > 0.7f ? GREEN : value > 0.3f ? YELLOW : RED;
    }

    public static void notched(GuiGraphics g, float x, float y, float w, float h, float n, int colour) {
        Draw.rect(g, x + n, y, w - 2 * n, n, colour);
        Draw.rect(g, x, y + n, w, h - 2 * n, colour);
        Draw.rect(g, x + n, y + h - n, w - 2 * n, n, colour);
    }

    public static void open(GuiGraphics g, float x, float y, float w, float h, float t, int colour) {
        Draw.rect(g, x + t, y, w - 2 * t, t, colour);
        Draw.rect(g, x + t, y + h - t, w - 2 * t, t, colour);
        Draw.rect(g, x, y + t, t, h - 2 * t, colour);
        Draw.rect(g, x + w - t, y + t, t, h - 2 * t, colour);
    }

    public static void inside(GuiGraphics g, float x, float y, float w, float h, float t, int top, int bottom) {
        Draw.vertical(g, x + t, y + t, w - 2 * t, h - 2 * t, top, bottom);
    }

    public static void sheet(GuiGraphics g, float x, float y, float w, float h) {
        notched(g, x - 9, y - 9, w + 18, h + 18, 6, 0xFF19181D);
        inside(g, x, y, w, h, 3.2f, 0xFF24232B, 0xFF18181D);
        Draw.window(g, x + 3.2f, y + 3.2f, w - 6.4f, h - 6.4f);
        Draw.glow(g, x + w * 0.12f, y, w * 0.55f, h * 0.6f, 0x20F03A28);
        Draw.glow(g, x + w * 0.95f, y + h, w * 0.5f, h * 0.6f, 0x164F5BB8);
        Draw.unwindow(g);
        open(g, x, y, w, h, 3.2f, FRAME);
    }

    public static void grid(GuiGraphics g, float x, float y, float w, float h, float step) {
        for (float at = step / 2; at < w; at += step) {
            Draw.rect(g, x + at, y, 0.5f, h, 0x12FFFFFF);
        }
        for (float at = step / 2; at < h; at += step) {
            Draw.rect(g, x, y + at, w, 0.5f, 0x12FFFFFF);
        }
        for (float ax = step / 2; ax < w; ax += step * 2) {
            for (float ay = step / 2; ay < h; ay += step * 2) {
                Draw.rect(g, x + ax - 2, y + ay - 0.1f, 4.5f, 0.8f, 0x706A6890);
                Draw.rect(g, x + ax - 0.1f, y + ay - 2, 0.8f, 4.5f, 0x706A6890);
            }
        }
    }

    public static float title(GuiGraphics g, String text, float x, float y, float size, int colour) {
        Draw.text(g, Face.TITLE, text, x, y + size / 12, size, Draw.mix(colour, colour & 0xFF000000, 0.34f));
        return Draw.text(g, Face.TITLE, text, x, y, size, colour);
    }

    public static void card(GuiGraphics g, float x, float y, float w, float h, int edge) {
        notched(g, x - 4, y - 4, w + 8, h + 8, 3, 0xFF1A1A1F);
        inside(g, x, y, w, h, 1, Draw.mix(DEEP, edge, 0.14f), DEEP);
        open(g, x, y, w, h, 1, edge);
    }

    public static void plate(GuiGraphics g, float x, float y, float w, float h, float alpha) {
        notched(g, x - 1.2f, y - 1.2f, w + 2.4f, h + 2.4f, 1.2f, Draw.fade(0xFF08090B, alpha));
        inside(g, x, y, w, h, 1.2f, Draw.fade(0xFF1C1D25, alpha), Draw.fade(0xFF0F1014, alpha));
        open(g, x, y, w, h, 1.2f, Draw.fade(0xFF2A2B33, alpha));
    }

    public static void box(GuiGraphics g, float x, float y, float w, float h, int colour) {
        notched(g, x, y, w, h, 1.6f, colour);
    }

    public static void bar(GuiGraphics g, float x, float y, float w, float h, int colour) {
        notched(g, x, y + 1.6f, w, h, 1.6f, Draw.mix(colour, 0xFF101015, 0.42f));
        notched(g, x, y, w, h, 1.6f, colour);
    }

    public static void header(GuiGraphics g, String text, String side, float x, float y, float w) {
        bar(g, x, y, w, 11, FRAME);
        Draw.sideways(g, x + 1.6f, y + 1.6f, w - 3.2f, 7.8f, 0x18FFFFFF, 0x00FFFFFF);
        Draw.text(g, Face.PIXEL, text, x + 6, y + 5.5f - Draw.half(Face.PIXEL, 7.4f), 7.4f, WHITE);
        Draw.right(g, Face.PIXEL, side, x + w - 6, y + 5.5f - Draw.half(Face.PIXEL, 7.4f), 7.4f, WHITE);
    }

    public static float tag(GuiGraphics g, String text, float x, float y, int colour, int ink) {
        float w = Draw.width(Face.PIXEL, text, 6.4f) + 7;
        Draw.rect(g, x, y + 1, w, 9, Draw.mix(colour, 0xFF000000, 0.3f));
        Draw.rect(g, x, y, w, 9, colour);
        Draw.text(g, Face.PIXEL, text, x + 3.5f, y + 4.5f - Draw.half(Face.PIXEL, 6.4f), 6.4f, ink);
        return w;
    }

    public static void label(GuiGraphics g, String text, float x, float y, float w, int colour, int ink) {
        bar(g, x, y, w, 10, colour);
        Draw.centre(g, Face.PIXEL, Draw.clip(Face.PIXEL, text, 6.6f, w - 4), x + w / 2, y + 5 - Draw.half(Face.PIXEL, 6.6f), 6.6f, ink);
    }

    public static void divider(GuiGraphics g, String text, String side, float x, float y, float w) {
        float half = Draw.width(Face.PIXEL, text, 7.4f) / 2;
        float right = side.isEmpty() ? 0 : Draw.width(Face.PIXEL, side, 7) + 8;
        Draw.rhomb(g, x + 3, y + 2.6f, 2.4f, 0.8f, FRAME);
        Draw.rhomb(g, x + w - 3, y + 2.6f, 2.4f, 0.8f, FRAME);
        Draw.rect(g, x + 7, y + 2.2f, w / 2 - half - 15, 0.9f, EDGE);
        Draw.rect(g, x + w / 2 + half + 8, y + 2.2f, w / 2 - half - 15 - right, 0.9f, EDGE);
        Draw.centre(g, Face.PIXEL, text, x + w / 2, y, 7.4f, WHITE);
        if (!side.isEmpty()) {
            Draw.right(g, Face.PIXEL, side, x + w - 10, y, 7, WHITE);
        }
    }

    public static void brackets(GuiGraphics g, float x, float y, float w, float h, float size, float t, int colour) {
        for (int i = 0; i < 4; i++) {
            boolean right = i % 2 == 1;
            boolean low = i > 1;
            Draw.rect(g, right ? x + w - size : x, low ? y + h - t : y, size, t, colour);
            Draw.rect(g, right ? x + w - t : x, low ? y + h - size : y, t, size, colour);
        }
    }

    public static void corners(GuiGraphics g, float x, float y, float w, float h, int colour) {
        for (int i = 0; i < 4; i++) {
            boolean right = i % 2 == 1;
            boolean low = i > 1;
            Draw.rect(g, right ? x + w - 7 : x + 1.6f, low ? y + h - 1.6f : y, 5.4f, 1.6f, colour);
            Draw.rect(g, right ? x + w - 1.6f : x, low ? y + h - 5 : y + 1.6f, 1.6f, 3.4f, colour);
        }
    }

    public static void button(GuiGraphics g, String text, float x, float y, float w, float h, boolean enabled, boolean hover) {
        boolean hot = enabled && hover;
        if (w < 24) {
            Draw.rect(g, x + 1, y + 2, w - 2, h - 1.6f, Draw.fade(0xFF15151A, enabled ? 1 : 0.4f));
            notched(g, x + 0.6f, y + 0.6f, w - 1.2f, h - 1.8f, 1.2f, hot ? RED : enabled ? 0xFF565564 : 0xFF2C2C35);
            Draw.centre(g, Face.PIXEL, text, x + w / 2, y + h / 2 - 0.3f - Draw.half(Face.PIXEL, 8), 8, enabled ? WHITE : DIM);
            return;
        }
        if (hot) {
            Draw.rect(g, x + 1.6f, y + 1.6f, w - 3.2f, h - 3.2f, 0xFF331A1C);
        }
        corners(g, x, y, w, h, !enabled ? 0xFF3A3A44 : hot ? 0xFFF2604E : 0xFFE4E2DC);
        Draw.centre(g, Face.PIXEL, text, x + w / 2, y + h / 2 - 2.2f, 7, enabled ? WHITE : DIM);
    }

    public static void solid(GuiGraphics g, String text, float x, float y, float w, float h, int colour, boolean enabled, boolean hover, boolean down) {
        int fill = !enabled ? 0xFF33323C : hover ? Draw.mix(colour, 0xFFFFFFFF, 0.14f) : colour;
        float push = down ? 1.4f : 0;
        Draw.rect(g, x + 1.6f, y + h - 1.6f, w - 3.2f, 1.6f, Draw.mix(fill, 0xFF000000, 0.35f));
        Draw.rect(g, x, y + 1.6f + push, w, h - 3.2f - push, Draw.mix(fill, 0xFF000000, 0.16f));
        Draw.rect(g, x + 1.6f, y + push, w - 3.2f, h - 1.6f - push, fill);
        Draw.rect(g, x + 1.6f, y + push, w - 3.2f, 1.6f, Draw.mix(fill, 0xFFFFFFFF, 0.24f));
        Draw.centre(g, Face.PIXEL, text, x + w / 2 + 0.6f, y + (h + push) / 2 - 0.2f - Draw.half(Face.PIXEL, 8), 8, 0x70000000);
        Draw.centre(g, Face.PIXEL, text, x + w / 2, y + (h + push) / 2 - 0.8f - Draw.half(Face.PIXEL, 8), 8, enabled ? WHITE : DIM);
    }

    public static void close(GuiGraphics g, float x, float y, boolean hover) {
        int red = hover ? 0xFFFF6554 : RED;
        Draw.rect(g, x + 1.4f, y + 10, 8.2f, 1.6f, RED_DARK);
        Draw.rect(g, x, y + 1.4f, 11, 8.2f, Draw.mix(red, 0xFF000000, 0.12f));
        Draw.rect(g, x + 1.4f, y, 8.2f, 10, red);
        Draw.rect(g, x + 1.4f, y, 8.2f, 1.4f, 0xFFFF8C7E);
        for (int i = 0; i < 5; i++) {
            Draw.rect(g, x + 3 + i, y + 2.8f + i, 1.2f, 1.2f, WHITE);
            Draw.rect(g, x + 7 - i, y + 2.8f + i, 1.2f, 1.2f, WHITE);
        }
    }

    public static void tile(GuiGraphics g, float x, float y, float r, int fill, int edge) {
        Draw.diamond(g, x, y, r, fill);
        if (edge != 0) {
            Draw.rhomb(g, x, y, r + 2.4f, 1.2f, edge);
        }
    }

    public static void emblem(GuiGraphics g, float x, float y, float r, int colour, int style, boolean lit) {
        Draw.glow(g, x, y, r * 1.5f, r * 1.5f, Draw.fade(colour, lit ? 0.5f : 0.28f));
        for (int side = -1; side <= 1; side += 2) {
            Draw.convex(g, colour, x, y + r * 1.03f, x + side * r * 0.32f, y + r * 0.86f, x + side * r * 0.27f, y + r * 0.7f, x, y + r * 0.96f);
            if (style % 3 == 0) {
                Draw.convex(g, colour, x + side * r * 1.05f, y + r * 0.08f, x + side * r * 0.92f, y - r * 0.22f, x + side * r * 0.72f, y - r * 0.31f, x + side * r * 0.95f, y - r * 0.02f);
            } else if (style % 3 == 1) {
                Draw.convex(g, colour, x + side * r * 0.72f, y + r * 0.26f, x + side * r * 0.74f, y + r * 0.5f, x + side * r * 0.46f, y + r * 0.54f);
            } else {
                Draw.convex(g, colour, x + side * r * 1.08f, y - r * 0.12f, x + side * r * 0.9f, y + r * 0.28f, x + side * r * 0.72f, y + r * 0.2f);
            }
        }
        Draw.diamond(g, x, y, r, colour);
        Draw.diamond(g, x, y, r * 0.95f, 0xFF101115);
    }

    public static void stripes(GuiGraphics g, float x, float y, float w, float h, float value, int colour, float drift) {
        int rim = Draw.mix(colour, 0xFFFFFFFF, 0.55f);
        int alpha = colour >>> 24;
        Draw.rect(g, x, y, w, h, rim);
        Draw.rect(g, x + 1.2f, y + 1.2f, w - 2.4f, h - 2.4f, Draw.mix(colour, alpha << 24 | 0x05060C, 0.88f));
        float fw = (w - 2.4f) * Math.max(0, Math.min(1, value));
        if (fw < 0.5f) {
            return;
        }
        Draw.rect(g, x + 1.2f, y + 1.2f, fw, h - 2.4f, colour);
        Draw.window(g, x + 1.2f, y + 1.2f, fw, h - 2.4f);
        int band = Draw.mix(colour, 0xFF000000, 0.16f);
        for (float at = -h - 10 + drift % 10; at < w; at += 10) {
            Draw.convex(g, band, x + at + h, y, x + at + h + 4.5f, y, x + at + 4.5f, y + h, x + at, y + h);
        }
        Draw.unwindow(g);
        if (value < 0.995f) {
            Draw.rect(g, x + 0.4f + fw, y + 1.2f, 0.9f, h - 2.4f, rim);
        }
    }

    public static float keyWidth(String key) {
        return Math.max(10, Draw.width(Face.PIXEL, key, 6.6f) + 6);
    }

    public static float hintWidth(String key, String text) {
        return keyWidth(key) + Draw.width(Face.TEXT, text, 6.6f) + 12;
    }

    public static float hint(GuiGraphics g, String key, String text, float x, float y, float alpha) {
        float kw = keyWidth(key);
        float w = hintWidth(key, text);
        Draw.rect(g, x, y, w, 14, Draw.fade(0xC0101115, alpha));
        Draw.frame(g, x, y, w, 14, 0.7f, Draw.fade(0xFFE8E6E0, alpha));
        Draw.rect(g, x + 2.4f, y + 2.4f, kw, 9.2f, Draw.fade(WHITE, alpha));
        Draw.centre(g, Face.PIXEL, key, x + 2.4f + kw / 2, y + 7 - Draw.half(Face.PIXEL, 6.6f), 6.6f, Draw.fade(DEEP, alpha));
        Draw.text(g, Face.TEXT, text, x + kw + 6.4f, y + 4.7f, 6.6f, Draw.fade(WHITE, alpha));
        return w;
    }

    public static String name(KeyMapping key) {
        String s = key.getTranslatedKeyMessage().getString();
        return s.length() == 1 ? s.toUpperCase() : s.replace("Left Shift", "Shift").replace("Left Control", "Ctrl");
    }

    public static String label(String id) {
        String s = id.replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static boolean over(double mx, double my, float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
